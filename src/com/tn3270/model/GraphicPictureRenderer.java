
package com.tn3270.model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.geom.Path2D;

import java.util.Map;
import java.util.TreeMap;

import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

import com.tn3270.util.EBCDIC;

/**
 * Initial renderer for IBM 3179-G Graphic Picture data.
 *
 * Uses a native 720 x 384 logical graphics surface. This class is independent
 * of Swing and GddmFrameBuffer.
 *
 * Coordinate orientation and color mapping are isolated here because their
 * precise 3179-G semantics still need verification.
 */
public final class GraphicPictureRenderer {

	public static final int WIDTH = 720;
	public static final int HEIGHT = 384;

	private static final Color DEFAULT_COLOR = Color.WHITE;

	private GraphicPictureRenderer() {
	}

	/**
	 * Render a parsed Graphic Picture into a transparent ARGB image.
	 */
	public static BufferedImage render(GraphicPictureParser.Picture picture) {
		return render(picture, null);
	}

	public static BufferedImage render(GraphicPictureParser.Picture picture, SymbolSetRegistry symbolSetRegistry) {

		BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);

		Graphics2D g = image.createGraphics();
		RenderStats stats = new RenderStats();

		try {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

			g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

			RenderState state = new RenderState();

			int segmentNumber = 0;

			for (GraphicPictureParser.Segment segment : picture.getSegments()) {

				segmentNumber++;

				if (segment.isInvisible() || segment.hasNoSegmentData()) {
					stats.skippedSegments++;
					continue;
				}

				stats.segmentsProcessed++;

				renderSegment(g, segment, state, symbolSetRegistry, stats, segmentNumber);
			}

			stats.completed = true;

		} catch (RuntimeException e) {
			if (stats.firstProblem == null) {
				stats.firstProblem = "Rendering exception: " + e.getMessage();
			}

			throw e;

		} finally {
			int minX = WIDTH;
			int minY = HEIGHT;
			int maxX = -1;
			int maxY = -1;
			long nonTransparent = 0;

			for (int y = 0; y < image.getHeight(); y++) {
				for (int x = 0; x < image.getWidth(); x++) {
					int pixel = image.getRGB(x, y);

					if ((pixel >>> 24) != 0) {
						nonTransparent++;

						minX = Math.min(minX, x);
						minY = Math.min(minY, y);
						maxX = Math.max(maxX, x);
						maxY = Math.max(maxY, y);
					}
				}
			}

			System.out.println("========== GRAPHIC IMAGE PIXEL SUMMARY ==========");
			System.out.println("Non-transparent pixels: " + nonTransparent);

			if (nonTransparent > 0) {
				System.out.printf("Visible bounds: (%d,%d) to (%d,%d), size=%dx%d%n", minX, minY, maxX, maxY,
						maxX - minX + 1, maxY - minY + 1);
			} else {
				System.out.println("Image is completely transparent.");
			}
			System.out.println("=================================================");
			g.dispose();
			stats.printSummary();
		}

		// Retain your existing pixel diagnostic for now.
		System.out.printf("Pixel left=%08X right=%08X outside=%08X%n", image.getRGB(80, 370), image.getRGB(170, 370),
				image.getRGB(250, 370));

		return image;
	}

	private static void renderSegment(Graphics2D g, GraphicPictureParser.Segment segment, RenderState state,
			SymbolSetRegistry symbolSetRegistry, RenderStats stats, int segmentNumber) {

		int lineType = 0;

		for (GraphicPictureParser.Order order : segment.getOrders()) {

			int code = order.getCode();
			byte[] operands = order.getOperands();

			int orderOffset = order.getSegmentOffset();

			stats.recordOrder(segmentNumber, orderOffset, code);

			try {

				switch (code) {
				case 0x00:
				case 0x01:
				case 0x04:
				case 0x3E:
					// No Operation, Comment, End Prologue.
					break;

				case 0x0A:
					// Set Color.
					if (operands.length != 1)
						throw invalidOrder(order, "Invalid Set Color operands");

					state.color = mapColor(operands[0] & 0xFF);
					break;

				case 0x26:
					// Set Extended Color.
					if (operands.length != 2)
						throw invalidOrder(order, "Invalid Set Extended Color operands");

					int extendedColor = ((operands[0] & 0xFF) << 8) | (operands[1] & 0xFF);

					state.color = mapExtendedColor(extendedColor);
					break;

				case 0x28:
					// Set Pattern Symbol.
					if (operands.length != 1)
						throw invalidOrder(order, "Invalid Set Pattern operands");

					state.patternSymbol = operands[0] & 0xFF;
					break;

				case 0x18:
					// Set Line Type.
					if (operands.length != 1)
						throw invalidOrder(order, "Invalid Set Line Type operands");

					lineType = operands[0] & 0xFF;

					if (lineType > 0x08)
						throw invalidOrder(order, String.format("Reserved line type 0x%02X", lineType));

					break;

				case 0x19:
					// Set Line Width.
					if (operands.length != 1)
						throw invalidOrder(order, "Invalid Set Line Width operands");

					state.lineWidth = mapLineWidth(operands[0] & 0xFF);
					break;

				case 0x21:
					// Set Current Position: X, Y.
					if (operands.length != 4)
						throw invalidOrder(order, "Invalid Set Current Position operands");

					state.x = coordinate(order, 0);
					state.y = coordinate(order, 2);
					state.hasCurrentPosition = true;
					break;

				case 0x22:
					// Set Arc Parameters.
					if (operands.length != 8) {
						throw invalidOrder(order, "Invalid Set Arc Parameters operands");
					}

					state.arcP = (short) unsignedShort(operands, 0);
					state.arcQ = (short) unsignedShort(operands, 2);
					state.arcR = (short) unsignedShort(operands, 4);
					state.arcS = (short) unsignedShort(operands, 6);
					state.arcParametersSet = true;
					break;

				case 0xC7:
					// Full Arc at Given Position.
					if (operands.length != 6) {
						throw invalidOrder(order, "Invalid Full Arc-at-Given-Position operands");
					}

					renderFullArc(g, order, state, lineType, coordinate(order, 0), coordinate(order, 2),
							unsignedShort(operands, 4));
					break;

				case 0x87:
					// Full Arc at Current Position.
					if (operands.length != 2) {
						throw invalidOrder(order, "Invalid Full Arc-at-Current-Position operands");
					}

					if (!state.hasCurrentPosition) {
						throw invalidOrder(order, "Full Arc-at-Current-Position has no current position");
					}

					renderFullArc(g, order, state, lineType, state.x, state.y, unsignedShort(operands, 0));
					break;

				case 0xC5:
					// Fillet at Given Position.
					// Four coordinate pairs: X0/Y0 through X3/Y3.
					if (operands.length != 16) {
						throw invalidOrder(order, "Invalid Fillet-at-Given-Position operands");
					}

					renderFillet(g, order, state, lineType,
							coordinate(order, 0), coordinate(order, 2),
							coordinate(order, 4), coordinate(order, 6),
							coordinate(order, 8), coordinate(order, 10),
							coordinate(order, 12), coordinate(order, 14));
					break;

				case 0x85:
					// Fillet at Current Position.
					// Current position is the starting point;
					// three coordinate pairs supply the remaining points.
					if (operands.length != 12) {
						throw invalidOrder(order, "Invalid Fillet-at-Current-Position operands");
					}

					if (!state.hasCurrentPosition) {
						throw invalidOrder(order, "Fillet-at-Current-Position has no current position");
					}

					renderFillet(g, order, state, lineType,
							state.x, state.y,
							coordinate(order, 0), coordinate(order, 2),
							coordinate(order, 4), coordinate(order, 6),
							coordinate(order, 8), coordinate(order, 10));
					break;

				case 0x33:
					// Set Character Cell:
					// CELLX, CELLY, CELLXF, CELLYF.
					if (operands.length != 8) {
						throw invalidOrder(order, "Invalid Set Character Cell operands");
					}

					state.characterCellWidth = coordinate(order, 0);
					state.characterCellHeight = coordinate(order, 2);
					state.characterCellFractionWidth = coordinate(order, 4);
					state.characterCellFractionHeight = coordinate(order, 6);
					break;

				case 0x34:
					if (operands.length != 4)
						throw invalidOrder(order, "Invalid Set Character Angle operands");

					state.characterAngleX = (short) unsignedShort(operands, 0);
					state.characterAngleY = (short) unsignedShort(operands, 2);
					break;

				case 0x35:
					if (operands.length != 4)
						throw invalidOrder(order, "Invalid Set Character Shear operands");

					state.characterShearX = (short) unsignedShort(operands, 0);
					state.characterShearY = (short) unsignedShort(operands, 2);
					break;

				case 0x38:
					if (operands.length != 1)
						throw invalidOrder(order, "Invalid Set Character Set operands");

					state.characterSet = operands[0] & 0xFF;

					if (state.characterSet != 0x00 && state.characterSet != 0xF0
							&& (state.characterSet < 0x40 || state.characterSet > 0xEF)) {
						throw invalidOrder(order, "Reserved Character Set identifier");
					}
					break;

				case 0x39:
					if (operands.length != 1)
						throw invalidOrder(order, "Invalid Set Character Precision operands");

					state.characterPrecision = operands[0] & 0xFF;

					if (state.characterPrecision > 0x03)
						throw invalidOrder(order, "Reserved Character Precision value");
					break;

				case 0x3A:
					if (operands.length != 1)
						throw invalidOrder(order, "Invalid Set Character Direction operands");

					state.characterDirection = operands[0] & 0xFF;

					if (state.characterDirection > 0x04)
						throw invalidOrder(order, "Reserved Character Direction value");
					break;

case 0x37:
    if (operands.length != 4) {
        throw invalidOrder(order, "Invalid Set Marker Cell operands");
    }

    state.markerCellWidth = coordinate(order, 0);
    state.markerCellHeight = coordinate(order, 2);
    break;

case 0x3B:
    if (operands.length != 1) {
        throw invalidOrder(order, "Invalid Set Marker Precision operands");
    }

    state.markerPrecision = operands[0] & 0xFF;

    if (state.markerPrecision > 0x03) {
        throw invalidOrder(order, "Reserved Marker Precision value");
    }
    break;

case 0x3C:
    if (operands.length != 1) {
        throw invalidOrder(order, "Invalid Set Marker Set operands");
    }

    state.markerSet = operands[0] & 0xFF;
    break;

case 0x29:
    if (operands.length != 1) {
        throw invalidOrder(order, "Invalid Set Marker Symbol operands");
    }

    state.markerSymbol = operands[0] & 0xFF;

    if (state.markerSymbol > 0x0A &&
            state.markerSymbol != 0x40 &&
            state.markerSymbol < 0x41) {
        throw invalidOrder(order, "Reserved Marker Symbol");
    }
    break;

case 0xC2:
    if (operands.length < 4 || (operands.length % 4) != 0) {
        throw invalidOrder(order, "Invalid Marker-at-Given-Position operands");
    }

    renderMarkers(g, order, state, true);
    break;

case 0x82:
    if (operands.length % 4 != 0) {
        throw invalidOrder(order, "Invalid Marker-at-Current-Position operands");
    }

    if (!state.hasCurrentPosition) {
        throw invalidOrder(order, "Marker-at-Current-Position has no current position");
    }

    renderMarkers(g, order, state, false);
    break;

				case 0x68:
					if (state.areaActive) {
						throw invalidOrder(order, "Nested Begin Area order");
					}

					byte[] areaOperands = order.getOperands();

					if (areaOperands.length != 1) {
						throw invalidOrder(order, "Invalid Begin Area operands");
					}

					int areaFlags = areaOperands[0] & 0xFF;

					if ((areaFlags & 0xFC) != 0) {
						throw invalidOrder(order, "Reserved Begin Area flag bits");
					}

					state.areaActive = true;
					state.areaBoundary = (areaFlags & 0x02) != 0;
					state.areaPath = new Path2D.Double();

					stats.areasBegun++;

					System.out.println("BEGIN AREA: flags=" + String.format("%02X", areaFlags));

					break;

				case 0x60:
					if (!state.areaActive) {
						throw invalidOrder(order, "End Area without Begin Area");
					}

					if (state.areaPath == null || state.areaPath.getCurrentPoint() == null) {
						throw invalidOrder(order, "End Area without area coordinates");
					}

					state.areaPath.closePath();

					// Fill the interior when the selected pattern is solid.
					if (state.patternSymbol == 0x10 && state.color != null) {
						g.setColor(state.color);
						System.out.println("FILL AREA: pattern=" + String.format("%02X", state.patternSymbol)
								+ " color=" + state.color + " bounds=" + state.areaPath.getBounds2D());
						g.fill(state.areaPath);
						stats.areasFilled++;
					} else if (state.patternSymbol != 0x0F && state.patternSymbol != 0x10) {
						throw invalidOrder(order,
								String.format("Unsupported area pattern 0x%02X", state.patternSymbol));
					}

					// Draw the boundary only when requested by Begin Area.
					if (state.areaBoundary && state.color != null) {
						BasicStroke stroke = createLineStroke(state.lineWidth, lineType);

						if (stroke != null) {
							g.setColor(state.color);
							g.setStroke(stroke);
							g.draw(state.areaPath);
						}
					}

					state.areaActive = false;
					state.areaBoundary = false;
					state.areaPath = null;

					break;

				case 0xC1:
					// Line at Given Position.
					// Inside an area, collect the polygon coordinates instead
					// of drawing individual line segments immediately.
					if (state.areaActive) {
						appendAreaCoordinates(order, state);
					} else {
						renderLineAtGivenPosition(g, order, state, lineType);
					}
					break;

				case 0x81:
					// Line at Current Position:
					// one or more X/Y endpoints.
					renderLineAtCurrentPosition(g, order, state, lineType);
					break;

				case 0xE1:
					// Relative Line at Given Position.
					if (operands.length < 6 || (operands.length % 2) != 0) {
						throw invalidOrder(order, "Invalid Relative Line-at-Given-Position operands");
					}

					renderRelativeLineAtGivenPosition(g, order, state, lineType);
					break;

				case 0xA1:
					if (operands.length < 2 || (operands.length % 2) != 0) {
						throw invalidOrder(order, "Invalid Relative Line-at-Current-Position operands");
					}

					renderRelativeLineAtCurrentPosition(g, order, state, lineType);
					break;

				case 0xD1:
					beginImageAtGivenPosition(order, state);
					break;

				case 0xC3:
					renderCharacterString(g, order, state, symbolSetRegistry, true);
					break;

				case 0x83:
					renderCharacterString(g, order, state, symbolSetRegistry, false);
					break;

				case 0x91:
					beginImageAtCurrentPosition(order, state);
					break;

				case 0x92:
					addImageData(order, state);
					break;

				case 0x93:
					endImage(g, order, state);
					break;

				default:
					throw invalidOrder(order, String.format("Renderer does not support order 0x%02X", code));
				}

			} catch (RuntimeException e) {

				stats.recordProblem(e.getMessage());

				if (state.areaActive || code == 0x68 || code == 0x60) {
					stats.areasRejected++;
				}

				throw e;
			}
		}

		if (state.imageActive) {

			stats.recordProblem("Segment ended while an image was still active");

			throw new IllegalArgumentException("Graphic Picture segment ended before End Image order");
		}

		if (state.areaActive) {

			stats.recordProblem("Segment ended while an area was still active");

			stats.areasRejected++;

			throw new IllegalArgumentException("Graphic Picture segment ended inside an area");
		}
	}

	private static BasicStroke createLineStroke(float width, int lineType) {

		float[] dash;

		switch (lineType) {
		case 0x00: // Drawing default
		case 0x07: // Solid
			dash = null;
			break;

		case 0x01: // Dotted
			dash = new float[] { 1, 3 };
			break;

		case 0x02: // Short dashed
			dash = new float[] { 4, 3 };
			break;

		case 0x03: // Dash-dot
			dash = new float[] { 6, 3, 1, 3 };
			break;

		case 0x04: // Double dotted
			dash = new float[] { 1, 2, 1, 2 };
			break;

		case 0x05: // Long dashed
			dash = new float[] { 8, 3 };
			break;

		case 0x06: // Dash-double-dot
			dash = new float[] { 8, 2, 1, 2, 1, 2 };
			break;

		case 0x08: // Invisible
			return null;

		default:
			throw new IllegalArgumentException(String.format("Unsupported line type 0x%02X", lineType));
		}

		if (dash == null)
			return new BasicStroke(width);

		return new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash, 0.0f);
	}


private static void renderMarkers(
        Graphics2D g,
        GraphicPictureParser.Order order,
        RenderState state,
        boolean givenPosition) {

    byte[] operands = order.getOperands();

    int x;
    int y;
    int offset;

    if (givenPosition) {
        if (operands.length < 4 || operands.length % 4 != 0) {
            throw invalidOrder(order, "Invalid Marker-at-Given-Position operands");
        }

        x = coordinate(order, 0);
        y = coordinate(order, 2);
        offset = 4;
    } else {
        if (operands.length % 4 != 0) {
            throw invalidOrder(order, "Invalid Marker-at-Current-Position operands");
        }

        x = state.x;
        y = state.y;
        offset = 0;
    }

    // The first marker is at the supplied position or current position.
    drawMarker(g, order, state, x, y);

    // Remaining coordinate pairs specify additional markers.
    while (offset < operands.length) {
        x = coordinate(order, offset);
        y = coordinate(order, offset + 2);

        drawMarker(g, order, state, x, y);

        offset += 4;
    }

    // The last marker position becomes the current position.
    state.x = x;
    state.y = y;
    state.hasCurrentPosition = true;
}

private static void drawMarker(
        Graphics2D g,
        GraphicPictureParser.Order order,
        RenderState state,
        int x,
        int y) {

    if (state.color == null || state.markerSymbol == 0x40) {
        return;
    }

    int width = state.markerCellWidth;
    int height = state.markerCellHeight;

    // Provisional fallback until the hardware default cell is established.
    if (width <= 0) width = 8;
    if (height <= 0) height = 8;

    int[] screen = transformCoordinate(x, y);

    Graphics2D mg = (Graphics2D) g.create();

    try {
        mg.translate(screen[0], screen[1]);
        mg.setColor(state.color);
        //mg.setStroke(new BasicStroke(
        //        Math.max(1.0f, state.lineWidth),
        //        BasicStroke.CAP_ROUND,
        //        BasicStroke.JOIN_ROUND));
		float markerStroke = Math.max(
        		1.0f,
        		Math.min(width, height) / 12.0f);

		mg.setStroke(new BasicStroke(
        		markerStroke,
        		BasicStroke.CAP_ROUND,
        		BasicStroke.JOIN_ROUND));

        //double hw = width / 2.0;
        //double hh = height / 2.0;
		//double inset = 1.0;
		double inset = markerStroke / 2.0 + 0.25;

		double hw = Math.max(0.5, width / 2.0 - inset);
		double hh = Math.max(0.5, height / 2.0 - inset);
		double markerWidth = hw * 2.0;
		double markerHeight = hh * 2.0;

        Path2D.Double path = new Path2D.Double();

        switch (state.markerSymbol) {

        case 0x00:
        case 0x01:
            // Drawing default / Cross.
            path.moveTo(-hw, -hh);
            path.lineTo(hw, hh);
            path.moveTo(-hw, hh);
            path.lineTo(hw, -hh);
            mg.draw(path);
            break;

        case 0x02:
            // Plus sign.
            path.moveTo(-hw, 0);
            path.lineTo(hw, 0);
            path.moveTo(0, -hh);
            path.lineTo(0, hh);
            mg.draw(path);
            break;

        case 0x03:
            // Hollow diamond.
            path.moveTo(0, -hh);
            path.lineTo(hw, 0);
            path.lineTo(0, hh);
            path.lineTo(-hw, 0);
            path.closePath();
            mg.draw(path);
            break;

        case 0x04:
            // Hollow square.
            //mg.draw(new Rectangle2D.Double(-hw, -hh, width, height));
			mg.draw(new Rectangle2D.Double(-hw, -hh, markerWidth, markerHeight));
            break;

        case 0x05:
            // Six-point star.
            drawMarkerStar(path, hw, hh, 6);
            mg.draw(path);
            break;

        case 0x06:
            // Eight-point star.
            drawMarkerStar(path, hw, hh, 8);
            mg.draw(path);
            break;

        case 0x07:
            // Shaded diamond.
            path.moveTo(0, -hh);
            path.lineTo(hw, 0);
            path.lineTo(0, hh);
            path.lineTo(-hw, 0);
            path.closePath();
            mg.fill(path);
            break;

        case 0x08:
            // Shaded square.
            //mg.fill(new Rectangle2D.Double(-hw, -hh, width, height));
			mg.fill(new Rectangle2D.Double(-hw, -hh, markerWidth, markerHeight));
            break;

        case 0x09:
            // Dot.
            double dotSize = Math.max(2.0, Math.min(width, height) / 5.0);
            mg.fill(new Ellipse2D.Double(
                    -dotSize / 2.0, -dotSize / 2.0,
                    dotSize, dotSize));
            break;

        case 0x0A:
            // Small circle.
            double diameter = Math.min(width, height) / 2.0;
            mg.draw(new Ellipse2D.Double(
                    -diameter / 2.0, -diameter / 2.0,
                    diameter, diameter));
            break;

        default:
            throw invalidOrder(order,
                    String.format("Unsupported marker symbol 0x%02X",
                            state.markerSymbol));
        }

    } finally {
        mg.dispose();
    }
}

private static void drawMarkerStar(
        Path2D.Double path,
        double halfWidth,
        double halfHeight,
        int points) {

    int vertices = points * 2;

    for (int i = 0; i < vertices; i++) {
        double angle = -Math.PI / 2.0
                + (Math.PI * i / points);

        double radius = (i % 2 == 0) ? 1.0 : 0.35;

        double px = Math.cos(angle) * halfWidth * radius;
        double py = Math.sin(angle) * halfHeight * radius;

        if (i == 0) {
            path.moveTo(px, py);
        } else {
            path.lineTo(px, py);
        }
    }

    path.closePath();
}

		private static void renderFillet(Graphics2D g, GraphicPictureParser.Order order,
			RenderState state, int lineType,
			int x0, int y0, int x1, int y1,
			int x2, int y2, int x3, int y3) {

		if (state.areaActive) {
			throw invalidOrder(order, "Fillet inside Begin Area is not yet supported");
		}

		BasicStroke stroke = createLineStroke(state.lineWidth, lineType);

		if (stroke != null && state.color != null) {
			Path2D.Double path = new Path2D.Double();
/*
			path.moveTo(
					transformCoordinate(x0, y0)[0],
					transformCoordinate(x0, y0)[1]);
					*/
			path.moveTo(x0, HEIGHT - 1.0 - y0);

			// First quarter-ellipse: P0, P1, midpoint(P1,P2).
			double midX = (x1 + x2) / 2.0;
			double midY = (y1 + y2) / 2.0;

			appendFilletArc(path, x0, y0, x1, y1, midX, midY);

			// Second quarter-ellipse: midpoint(P1,P2), P2, P3.
			appendFilletArc(path, midX, midY, x2, y2, x3, y3);

			g.setColor(state.color);
			g.setStroke(stroke);
			g.draw(path);
		}

		// The final point becomes the current position.
		state.x = x3;
		state.y = y3;
		state.hasCurrentPosition = true;
	}

private static void appendFilletArc(Path2D.Double path,
        double ax, double ay,
        double bx, double by,
        double cx, double cy) {

    double ux = bx - ax;
    double uy = by - ay;
    double vx = cx - bx;
    double vy = cy - by;

    final int steps = 128;

    for (int i = 1; i <= steps; i++) {
        double angle = (Math.PI / 2.0) * i / steps;

        double sin = Math.sin(angle);
        double oneMinusCos = 1.0 - Math.cos(angle);

        double x = ax + ux * sin + vx * oneMinusCos;
        double y = ay + uy * sin + vy * oneMinusCos;

        // Preserve fractional coordinates through the path.
        path.lineTo(x, HEIGHT - 1.0 - y);
    }
}

	private static void appendFilletArcOld(Path2D.Double path,
			double ax, double ay,
			double bx, double by,
			double cx, double cy) {

		double px = bx - ax;
		double py = by - ay;
		double qx = cx - bx;
		double qy = cy - by;

		final int steps = 32;

		for (int i = 1; i <= steps; i++) {
			double angle = (Math.PI / 2.0) * i / steps;

			double sin = Math.sin(angle);
			double oneMinusCos = 1.0 - Math.cos(angle);

			double x = ax + px * sin + qx * oneMinusCos;
			double y = ay + py * sin + qy * oneMinusCos;

			int[] point = transformCoordinate(
					(int) Math.round(x),
					(int) Math.round(y));

			path.lineTo(point[0], point[1]);
		}
	}

	private static void renderRelativeLineAtGivenPosition(Graphics2D g, GraphicPictureParser.Order order,
			RenderState state, int lineType) {

		byte[] operands = order.getOperands();

		if (operands.length < 4 || (operands.length % 2) != 0) {
			throw invalidOrder(order, "Invalid Relative Line-at-Given-Position operands");
		}

		int x = coordinate(order, 0);
		int y = coordinate(order, 2);

		// The first four bytes establish the starting position.
		// Remaining bytes are signed X/Y offset pairs.
		for (int offset = 4; offset < operands.length; offset += 2) {

			int dx = operands[offset];
			int dy = operands[offset + 1];

			int nextX = x + dx;
			int nextY = y + dy;

			drawLine(g, state, lineType, x, y, nextX, nextY);

			x = nextX;
			y = nextY;
		}

		state.x = x;
		state.y = y;
		state.hasCurrentPosition = true;
	}

	private static void renderRelativeLineAtCurrentPosition(Graphics2D g, GraphicPictureParser.Order order,
			RenderState state, int lineType) {

		byte[] operands = order.getOperands();

		if ((operands.length % 2) != 0) {
			throw invalidOrder(order, "Invalid Relative Line-at-Current-Position operands");
		}

		if (!state.hasCurrentPosition) {
			throw invalidOrder(order, "Relative Line-at-Current-Position has no current position");
		}

		int x = state.x;
		int y = state.y;

		for (int offset = 0; offset < operands.length; offset += 2) {

			int dx = operands[offset];
			int dy = operands[offset + 1];

			int nextX = x + dx;
			int nextY = y + dy;

			drawLine(g, state, lineType, x, y, nextX, nextY);

			x = nextX;
			y = nextY;
		}

		state.x = x;
		state.y = y;
	}

	private static void renderLineAtGivenPosition(Graphics2D g, GraphicPictureParser.Order order, RenderState state,
			int lineType) {

		byte[] operands = order.getOperands();

		if (operands.length < 8 || (operands.length % 4) != 0)
			throw invalidOrder(order, "Invalid Line-at-Given-Position operands");

		int x = coordinate(order, 0);
		int y = coordinate(order, 2);

		for (int offset = 4; offset < operands.length; offset += 4) {
			int nextX = coordinate(order, offset);
			int nextY = coordinate(order, offset + 2);

			drawLine(g, state, lineType, x, y, nextX, nextY);

			x = nextX;
			y = nextY;
		}

		state.x = x;
		state.y = y;
		state.hasCurrentPosition = true;
	}

	private static void renderLineAtCurrentPosition(Graphics2D g, GraphicPictureParser.Order order, RenderState state,
			int lineType) {

		byte[] operands = order.getOperands();

		if (operands.length < 4 || (operands.length % 4) != 0)
			throw invalidOrder(order, "Invalid Line-at-Current-Position operands");

		if (!state.hasCurrentPosition)
			throw invalidOrder(order, "Line-at-Current-Position has no current position");

		int x = state.x;
		int y = state.y;

		for (int offset = 0; offset < operands.length; offset += 4) {
			int nextX = coordinate(order, offset);
			int nextY = coordinate(order, offset + 2);

			drawLine(g, state, lineType, x, y, nextX, nextY);

			x = nextX;
			y = nextY;
		}

		state.x = x;
		state.y = y;
	}

	private static void renderFullArc(Graphics2D g, GraphicPictureParser.Order order, RenderState state, int lineType,
			int centerX, int centerY, int multiplier) {

		if (!state.arcParametersSet) {
			throw invalidOrder(order, "Full Arc issued before Set Arc Parameters");
		}

		if (multiplier == 0) {
			throw invalidOrder(order, "Full Arc has a zero multiplier");
		}

		BasicStroke stroke = createLineStroke(state.lineWidth, lineType);

		if (stroke == null || state.color == null) {
			return;
		}

		// M is an unsigned 8.8 fixed-point multiplier.
		double scale = multiplier / 256.0;

		// Major-axis vector: (P, S).
		// Minor-axis vector: (R, Q).
		double majorX = state.arcP * scale;
		double majorY = state.arcS * scale;
		double minorX = state.arcR * scale;
		double minorY = state.arcQ * scale;

		Path2D.Double path = new Path2D.Double();

		final int steps = 128;

		for (int i = 0; i <= steps; i++) {
			double angle = 2.0 * Math.PI * i / steps;

			double x = centerX + majorX * Math.cos(angle) + minorX * Math.sin(angle);

			double y = centerY + majorY * Math.cos(angle) + minorY * Math.sin(angle);

			int[] point = transformCoordinate((int) Math.round(x), (int) Math.round(y));

			if (i == 0) {
				path.moveTo(point[0], point[1]);
			} else {
				path.lineTo(point[0], point[1]);
			}
		}

		path.closePath();

		g.setColor(state.color);
		g.setStroke(stroke);
		g.draw(path);
	}

	private static void renderCharacterString(Graphics2D g, GraphicPictureParser.Order order, RenderState state,
			SymbolSetRegistry symbolSetRegistry, boolean atGivenPosition) {

		byte[] operands = order.getOperands();

		int offset = 0;
		double x;
		double y;

		if (atGivenPosition) {
			if (operands.length < 4) {
				throw invalidOrder(order, "Character String-at-Given-Position requires coordinates");
			}

			x = coordinate(order, 0);
			y = coordinate(order, 2);
			offset = 4;
		} else {
			if (!state.hasCurrentPosition) {
				throw invalidOrder(order, "Character String-at-Current-Position has no current position");
			}

			x = state.x;
			y = state.y;
		}

		if (offset >= operands.length) {
			throw invalidOrder(order, "Empty Character String");
		}

		if (state.characterSet == 0x00) {
			throw invalidOrder(order, "Drawing-default character set is not yet supported");
		}

		// Provisional character advancement:
		// Use the explicitly specified cell width when available.
		// Otherwise use the 3179-G default of 9 pels.
		// This affects positioning only, never glyph dimensions.
		int cellAdvance = state.characterCellWidth > 0 ? state.characterCellWidth : 9;

		int cellAdvanceY = state.characterCellHeight > 0 ? state.characterCellHeight : 16;

		if (state.characterDirection > 0x04) {
			throw invalidOrder(order, "Character direction is not supported: " + state.characterDirection);
		}

		// The 3179-G supports only the four cardinal character angles.
		if (state.characterAngleX == 0 && state.characterAngleY == 0) {
			throw invalidOrder(order, "Character angle vector must be nonzero");
		}

		double characterAngle = Math.atan2(state.characterAngleY, state.characterAngleX);

		double baselineX = Math.cos(characterAngle);
		double baselineY = Math.sin(characterAngle);

		double advanceX;
		double advanceY;

		if (state.characterPrecision == 0x01) {
			switch (state.characterDirection) {
			case 0x00:
			case 0x01:
				advanceX = baselineX * cellAdvance;
				advanceY = baselineY * cellAdvance;
				break;

			case 0x02:
				advanceX = -baselineY * cellAdvanceY;
				advanceY = baselineX * cellAdvanceY;
				break;

			case 0x03:
				advanceX = -baselineX * cellAdvance;
				advanceY = -baselineY * cellAdvance;
				break;

			case 0x04:
				advanceX = baselineY * cellAdvanceY;
				advanceY = -baselineX * cellAdvanceY;
				break;

			default:
				throw invalidOrder(order, "Unsupported character direction");
			}
		} else {
			// Device-specific character precision:
			// Retain cardinal advancement directions.
			switch (state.characterDirection) {
			case 0x00:
			case 0x01:
				advanceX = cellAdvance;
				advanceY = 0;
				break;

			case 0x02:
				advanceX = 0;
				advanceY = cellAdvanceY;
				break;

			case 0x03:
				advanceX = -cellAdvance;
				advanceY = 0;
				break;

			case 0x04:
				advanceX = 0;
				advanceY = -cellAdvanceY;
				break;

			default:
				throw invalidOrder(order, "Unsupported character direction");
			}
		}

		// Shear
		double shearRatio = 0.0;

		if (state.characterPrecision == 0x03) {
			int hx = state.characterShearX;
			int hy = state.characterShearY;

			if (hx == 0 && hy == 0) {
				// Drawing default: upright characters.
				shearRatio = 0.0;
			} else if (hy == 0) {
				throw new IllegalStateException("Invalid character shear: HY is zero");
			} else {
				shearRatio = (double) hx / hy;
			}
		}

		for (int i = offset; i < operands.length; i++) {
			int codePoint = operands[i] & 0xFF;
			int drawX = (int) Math.round(x);
			int drawY = (int) Math.round(y);

			// Convert the GOCA baseline position to screen coordinates.
			int[] screenPosition = transformCoordinate(drawX, drawY);

			drawX = screenPosition[0];
			drawY = screenPosition[1];

			Graphics2D characterGraphics = (Graphics2D) g.create();

			try {
				// Anchor transformations at the character's drawing position.
				characterGraphics.translate(drawX, drawY);

				// Preserve the existing character-angle behavior.
				if (characterAngle != 0.0) {
					characterGraphics.rotate(-characterAngle);
				}

				// Character shear applies to stroke precision (mode 3).
				if (state.characterPrecision == 0x03 && shearRatio != 0.0) {
					characterGraphics.shear(-shearRatio, 0.0);
				}

				if (state.characterSet == 0xF0) {
					char character = EBCDIC.EBCDIC_TO_ASCII[codePoint];

					if (character != '\0' && state.color != null) {
						characterGraphics.setColor(state.color);
						characterGraphics.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

						FontMetrics metrics = characterGraphics.getFontMetrics();
						int baseline = metrics.getAscent() + 2;
						System.out.printf(
								"CHAR RENDER: precision=%02X charset=%02X shear=(%d,%d) ratio=%.4f angle=%.4f%n",
								state.characterPrecision, state.characterSet, state.characterShearX,
								state.characterShearY, shearRatio, characterAngle);
						characterGraphics.drawString(String.valueOf(character), 0, baseline);
					}

				} else if (state.characterSet >= 0x40 && state.characterSet <= 0xEF) {

					BufferedImage glyph = symbolSetRegistry.glyph((byte) state.characterSet, codePoint);

					if (glyph != null && state.color != null) {
						characterGraphics.drawImage(glyph, 0, 0, null);
					}
				}

			} finally {
				characterGraphics.dispose();
			}

			// Advance in GOCA coordinates, not screen coordinates.
			x += advanceX;
			y += advanceY;
		}

		state.x = (int) Math.round(x);
		state.y = (int) Math.round(y);
		state.hasCurrentPosition = true;

	}

	private static void appendAreaCoordinates(GraphicPictureParser.Order order, RenderState state) {

		byte[] operands = order.getOperands();

		if (operands.length < 8 || (operands.length % 4) != 0) {
			throw invalidOrder(order, "Invalid area coordinate operands");
		}

		if (state.areaPath == null) {
			throw invalidOrder(order, "Area has no active path");
		}

		for (int offset = 0; offset < operands.length; offset += 4) {

			int x = coordinate(order, offset);
			int y = coordinate(order, offset + 2);

			int[] point = transformCoordinate(x, y);

			if (offset == 0 && state.areaPath.getCurrentPoint() == null) {
				state.areaPath.moveTo(point[0], point[1]);
			} else {
				state.areaPath.lineTo(point[0], point[1]);
			}

			state.x = x;
			state.y = y;
			state.hasCurrentPosition = true;
		}
	}

	private static void beginImageAtGivenPosition(GraphicPictureParser.Order order, RenderState state) {

		byte[] operands = order.getOperands();

		if (operands.length != 10 && operands.length != 14) {
			throw invalidOrder(order, "Invalid Begin Image operands");
		}

		int x = coordinate(order, 0);
		int y = coordinate(order, 2);
		int format = unsignedShort(operands, 4);
		int width = unsignedShort(operands, 6);
		int height = unsignedShort(operands, 8);

		beginImage(order, state, x, y, format, width, height);

		if (operands.length == 14) {
			state.imageDisplayWidth = unsignedShort(operands, 10);
			state.imageDisplayHeight = unsignedShort(operands, 12);
		}
	}

	private static void beginImageAtCurrentPosition(GraphicPictureParser.Order order, RenderState state) {

		byte[] operands = order.getOperands();

		if (operands.length != 6) {
			throw invalidOrder(order, "Invalid Begin Image operands");
		}

		if (!state.hasCurrentPosition) {
			throw invalidOrder(order, "Begin Image at Current Position has no current position");
		}

		int format = unsignedShort(operands, 0);
		int width = unsignedShort(operands, 2);
		int height = unsignedShort(operands, 4);

		beginImage(order, state, state.x, state.y, format, width, height);
	}

	private static void beginImage(GraphicPictureParser.Order order, RenderState state, int x, int y, int format,
			int width, int height) {

		if (state.imageActive) {
			throw invalidOrder(order, "Nested Begin Image order");
		}

		if (format != 0) {
			throw invalidOrder(order, "Unsupported image format: " + format);
		}

		if (width <= 0 || height <= 0) {
			throw invalidOrder(order, "Invalid image dimensions");
		}

		int bytesPerRow = (width + 7) / 8;

		if (bytesPerRow > 255) {
			throw invalidOrder(order, "Image row exceeds Image Data order capacity");
		}

		long pixelCount = (long) width * height;

		if (pixelCount > 720L * 384L) {
			throw invalidOrder(order, "Image exceeds graphics display dimensions");
		}

		state.imageX = x;
		state.imageY = y;
		state.imageWidth = width;
		state.imageHeight = height;

		// Default display dimensions to the source bitmap dimensions.
		// Optional IMAGEWIDTH and IMAGEDEPTH will override these.
		state.imageDisplayWidth = width;
		state.imageDisplayHeight = height;

		state.imageRows = 0;
		state.imagePixels = new int[(int) pixelCount];
		state.imageActive = true;
	}

	private static void addImageData(GraphicPictureParser.Order order, RenderState state) {

		if (!state.imageActive) {
			throw invalidOrder(order, "Image Data without Begin Image");
		}

		if (state.imageRows >= state.imageHeight) {
			throw invalidOrder(order, "Too many Image Data rows");
		}

		byte[] data = order.getOperands();

		int bytesPerRow = (state.imageWidth + 7) / 8;

		if (data.length != bytesPerRow) {
			throw invalidOrder(order, "Invalid Image Data row length");
		}

		int row = state.imageRows;
		int pixelOffset = row * state.imageWidth;

		for (int x = 0; x < state.imageWidth; x++) {
			int byteIndex = x / 8;
			int bitIndex = 7 - (x % 8);

			boolean on = ((data[byteIndex] & 0xFF) & (1 << bitIndex)) != 0;

			if (on && state.color != null) {
				state.imagePixels[pixelOffset + x] = state.color.getRGB();
			}
			// Off pixels remain transparent.
		}

		state.imageRows++;
	}

	private static void endImage(Graphics2D g, GraphicPictureParser.Order order, RenderState state) {

		if (!state.imageActive) {
			throw invalidOrder(order, "End Image without Begin Image");
		}

		if (state.imageRows != state.imageHeight) {
			throw invalidOrder(order, "Image ended before all rows were supplied");
		}

		BufferedImage image = new BufferedImage(state.imageWidth, state.imageHeight, BufferedImage.TYPE_INT_ARGB);

		image.setRGB(0, 0, state.imageWidth, state.imageHeight, state.imagePixels, 0, state.imageWidth);

		int screenX = state.imageX;
		int screenY = HEIGHT - state.imageY - state.imageDisplayHeight;

		g.drawImage(image, screenX, screenY, state.imageDisplayWidth, state.imageDisplayHeight, null);

		state.imageActive = false;
		state.imagePixels = null;
		state.imageRows = 0;
	}

	private static int unsignedShort(byte[] data, int offset) {
		return ((data[offset] & 0xFF) << 8) | (data[offset + 1] & 0xFF);
	}

	private static int coordinate(GraphicPictureParser.Order order, int offset) {

		return order.getUnsignedCoordinate(offset);
	}

	/**
	 * The coordinate transform is deliberately isolated.
	 *
	 * Current diagnostic assumption: X increases rightward; Y increases downward.
	 * No scaling is applied because the logical surface is 720 x 384.
	 */
	private static int[] transformCoordinate(int x, int y) {
		int imageX = x;
		int imageY = HEIGHT - 1 - y;

		return new int[] { imageX, imageY };
	}

	private static void drawLine(Graphics2D g, RenderState state, int lineType, int x1, int y1, int x2, int y2) {

		if (state.areaActive && !state.areaBoundary) {
			return;
		}

		// Line type 08 is invisible.
		BasicStroke stroke = createLineStroke(state.lineWidth, lineType);

		if (stroke == null || state.color == null)
			return;

		int[] p1 = transformCoordinate(x1, y1);
		int[] p2 = transformCoordinate(x2, y2);

		System.out.printf("Drawing line: (%d,%d) -> (%d,%d), " + "color=%s, width=%.1f, lineType=%02X%n", p1[0], p1[1],
				p2[0], p2[1], state.color, state.lineWidth, lineType);

		g.setColor(state.color);
		g.setStroke(stroke);

		g.drawLine(p1[0], p1[1], p2[0], p2[1]);
	}

	/**
	 * Verify the actual 3179-G color-code assignments before relying on this
	 * mapping for hardware-fidelity testing.
	 */
	private static Color mapColor(int value) {
		switch (value) {
		case 0:
			return DEFAULT_COLOR; // Drawing default
		case 1:
			return Color.BLUE;
		case 2:
			return Color.RED;
		case 3:
			return Color.PINK;
		case 4:
			return Color.GREEN;
		case 5:
			return Color.CYAN; // Turquoise approximation
		case 6:
			return Color.YELLOW;
		case 7:
			return Color.WHITE;
		case 8:
			return Color.BLACK;

		default:
			throw new IllegalArgumentException(String.format("Reserved Set Color value 0x%02X", value));
		}
	}

	/**
	 * Map the 3179-G two-byte Set Extended Color value.
	 *
	 * FF07 is Neutral White / Multicolor. FF08 is Background Defaults. Since this
	 * renderer produces a transparent overlay, Background Defaults is not directly
	 * drawable and is represented as null.
	 *
	 * FFxx values otherwise use the corresponding 000x color.
	 */
	private static Color mapExtendedColor(int value) {

		switch (value) {
		case 0x0000:
		case 0xFF00:
			return DEFAULT_COLOR;

		case 0x0001:
		case 0xFF01:
			return Color.BLUE;

		case 0x0002:
		case 0xFF02:
			return Color.RED;

		case 0x0003:
		case 0xFF03:
			return Color.PINK;

		case 0x0004:
		case 0xFF04:
			return Color.GREEN;

		case 0x0005:
		case 0xFF05:
			return Color.CYAN; // Turquoise approximation

		case 0x0006:
		case 0xFF06:
			return Color.YELLOW;

		case 0x0007:
		case 0xFF07:
			// FF07: Neutral White / Multicolor.
			return Color.WHITE;

		case 0x0008:
			return Color.BLACK;

		case 0xFF08:
			// Background Defaults
			return Color.BLUE; // DEBUG only!!!
		// return null;

		default:
			throw new IllegalArgumentException(String.format("Reserved Set Extended Color value 0x%04X", value));
		}
	}

	/**
	 * 3179-G Set Line Width: 00 = drawing default 01 = normal line Other values =
	 * thick line
	 *
	 * Pixel widths are renderer approximations.
	 */
	private static float mapLineWidth(int value) {
		switch (value) {
		case 0x00:
		case 0x01:
			return 1.0f;

		default:
			return 3.0f;
		}
	}

	private static IllegalArgumentException invalidOrder(GraphicPictureParser.Order order, String message) {

		return new IllegalArgumentException(message + " at segment offset " + order.getSegmentOffset());
	}

	private static final class RenderStats {

		int segmentsProcessed;
		int skippedSegments;

		int areasBegun;
		int areasFilled;
		int areasRejected;

		boolean completed;

		String firstProblem;

		final Map<Integer, Integer> orderCounts = new TreeMap<>();
		final Map<Integer, Integer> segmentOrderCounts = new TreeMap<>();

		int currentSegment;
		int currentOffset;
		int currentCode;

		void recordOrder(int segment, int offset, int code) {

			currentSegment = segment;
			currentOffset = offset;
			currentCode = code;

			orderCounts.merge(code, 1, Integer::sum);
			segmentOrderCounts.merge(segment, 1, Integer::sum);
		}

		void recordProblem(String message) {

			if (firstProblem == null) {
				firstProblem = String.format("Segment %d, offset %d, order %02X: %s", currentSegment, currentOffset,
						currentCode, message);
			}
		}

		void printSummary() {

			System.out.println();
			System.out.println("========== GOCA RENDER SUMMARY ==========");

			System.out.println("Segments processed : " + segmentsProcessed);
			System.out.println("Segments skipped   : " + skippedSegments);
			System.out.println("Areas begun        : " + areasBegun);
			System.out.println("Areas filled       : " + areasFilled);
			System.out.println("Areas rejected     : " + areasRejected);
			System.out.println("Rendering completed: " + completed);

			System.out.println();
			System.out.println("Orders by segment:");

			for (Map.Entry<Integer, Integer> entry : segmentOrderCounts.entrySet()) {

				System.out.printf("  Segment %d: %d orders%n", entry.getKey(), entry.getValue());
			}

			System.out.println();
			System.out.println("Order counts:");

			for (Map.Entry<Integer, Integer> entry : orderCounts.entrySet()) {

				System.out.printf("  %02X : %d%n", entry.getKey(), entry.getValue());
			}

			System.out.println();

			if (firstProblem != null) {
				System.out.println("FIRST PROBLEM:");
				System.out.println("  " + firstProblem);
			} else {
				System.out.println("No rendering errors recorded.");
			}

			System.out.println("=========================================");
			System.out.println();
		}
	}

	private static final class RenderState {
		int x;
		int y;
		boolean hasCurrentPosition;
		boolean areaActive;
		boolean areaBoundary;
		boolean imageActive;
		int imageX;
		int imageY;
		int imageWidth;
		int imageHeight;
		int imageRows;
		int[] imagePixels;

		float lineWidth = 1.0f;
		Color color = DEFAULT_COLOR;

		// Character attributes.
		int characterCellWidth;
		int characterCellHeight;
		int characterCellFractionWidth;
		int characterCellFractionHeight;

		int characterAngleX;
		int characterAngleY;

		int characterShearX;
		int characterShearY;

		int characterSet = 0x00;
		int characterPrecision = 0x00;
		int characterDirection = 0x00;
		int patternSymbol = 0x0F;
		Path2D.Double areaPath;

		int imageDisplayWidth;
		int imageDisplayHeight;

		// Full Arc parameters, established by Set Arc Parameters (22).
		int arcP;
		int arcQ;
		int arcR;
		int arcS;
		boolean arcParametersSet;

		// Marker attributes.
		int markerCellWidth;
		int markerCellHeight;
		int markerPrecision;
		int markerSet;
		int markerSymbol;
	}
}
