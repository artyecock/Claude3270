
package com.tn3270.model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.geom.Path2D;

import java.util.Map;
import java.util.TreeMap;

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

		try {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

			g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

			RenderState state = new RenderState();

			for (GraphicPictureParser.Segment segment : picture.getSegments()) {

				if (segment.isInvisible() || segment.hasNoSegmentData())
					continue;

				renderSegment(g, segment, state, symbolSetRegistry);
			}
		} finally {
			g.dispose();
		}

               System.out.printf(
    "Pixel left=%08X right=%08X outside=%08X%n",
    image.getRGB(80, 370),
    image.getRGB(170, 370),
    image.getRGB(250, 370));

		return image;
	}

    private static void renderSegment(
        Graphics2D g,
        GraphicPictureParser.Segment segment,
        RenderState state,
        SymbolSetRegistry symbolSetRegistry) {

		int lineType = 0;

		for (GraphicPictureParser.Order order : segment.getOrders()) {

			int code = order.getCode();
			byte[] operands = order.getOperands();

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

              case 0x33:
                // Set Character Cell:
                // CELLX, CELLY, CELLXF, CELLYF.
                if (operands.length != 8) {
                    throw invalidOrder(order,
                            "Invalid Set Character Cell operands");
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
/*
			case 0x68:
				if (state.areaActive) {
					throw invalidOrder(order, "Nested Begin Area order");
				}

				byte[] areaOperands = order.getOperands();
				if (areaOperands.length != 1) {
					throw invalidOrder(order, "Invalid Begin Area operands");
				}

				state.areaActive = true;
				state.areaBoundary = (areaOperands[0] & 0x02) != 0;
				break;
*/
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
                System.out.println("BEGIN AREA: flags=" +
        String.format("%02X", areaFlags));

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
                    System.out.println("FILL AREA: pattern=" +
        String.format("%02X", state.patternSymbol) +
        " color=" + state.color +
        " bounds=" + state.areaPath.getBounds2D());
                    g.fill(state.areaPath);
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
/*
			case 0x60:
				if (!state.areaActive) {
					throw invalidOrder(order, "End Area without Begin Area");
				}

				state.areaActive = false;
				state.areaBoundary = false;
				break;
*/
/*
			case 0xC1:
				// Line at Given Position:
				// X0, Y0, followed by one or more X/Y endpoints.
				renderLineAtGivenPosition(g, order, state, lineType);
				break;
*/
			case 0x81:
				// Line at Current Position:
				// one or more X/Y endpoints.
				renderLineAtCurrentPosition(g, order, state, lineType);
				break;

			case 0xE1:
				// Relative Line at Given Position.
				renderRelativeLineAtGivenPosition(g, order, state, lineType);
				break;

			case 0xA1:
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
/*
			case 0xC3:
			case 0x83:
				//renderCharacterString(g, order, state);
                throw invalidOrder(order,
                    "Character String rendering not yet implemented");
				break;
*/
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
		}

		if (state.areaActive) {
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

private static void renderCharacterString(
        Graphics2D g,
        GraphicPictureParser.Order order,
        RenderState state,
        SymbolSetRegistry symbolSetRegistry,
        boolean atGivenPosition) {

    byte[] operands = order.getOperands();

    int offset = 0;
    double x;
    double y;

    if (atGivenPosition) {
        if (operands.length < 4) {
            throw invalidOrder(order,
                    "Character String-at-Given-Position requires coordinates");
        }

        x = coordinate(order, 0);
        y = coordinate(order, 2);
        offset = 4;
    } else {
        if (!state.hasCurrentPosition) {
            throw invalidOrder(order,
                    "Character String-at-Current-Position has no current position");
        }

        x = state.x;
        y = state.y;
    }

    if (offset >= operands.length) {
        throw invalidOrder(order, "Empty Character String");
    }

    if (state.characterSet == 0x00) {
        throw invalidOrder(order,
                "Drawing-default character set is not yet supported");
    }

    // Provisional character advancement:
    // Use the explicitly specified cell width when available.
    // Otherwise use the 3179-G default of 9 pels.
    // This affects positioning only, never glyph dimensions.
    int cellAdvance = state.characterCellWidth > 0
            ? state.characterCellWidth
            : 9;

    int cellAdvanceY = state.characterCellHeight > 0
            ? state.characterCellHeight
            : 16;

    if (state.characterDirection > 0x04) {
        throw invalidOrder(order,
                "Character direction is not supported: "
                        + state.characterDirection);
    }

    // The 3179-G supports only the four cardinal character angles.
    //if (state.characterAngleX != 0
    //        && state.characterAngleY != 0) {
    //    throw invalidOrder(order,
    //            "Character angle with nonzero X and Y is unsupported");
    //}
    if (state.characterAngleX == 0
        && state.characterAngleY == 0) {
    throw invalidOrder(order,
            "Character angle vector must be nonzero");
    }

    double characterAngle = Math.atan2(
        state.characterAngleY,
        state.characterAngleX);

    double baselineX = Math.cos(characterAngle);
double baselineY = Math.sin(characterAngle);

double advanceX;
double advanceY;

//if (state.characterPrecision == 0x01) {

    // Device-specific string precision:
    // Advance along the Character Angle baseline.
//    advanceX = Math.cos(characterAngle) * cellAdvance;
//    advanceY = Math.sin(characterAngle) * cellAdvance;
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
            throw invalidOrder(order,
                    "Unsupported character direction");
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
            throw invalidOrder(order,
                    "Unsupported character direction");
    }
}
/*
double advanceX;
double advanceY;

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
        throw invalidOrder(order,
                "Unsupported character direction");
}
*/
        for (int i = offset; i < operands.length; i++) {
        int codePoint = operands[i] & 0xFF;
        int drawX = (int) Math.round(x);
        int drawY = (int) Math.round(y);

        Graphics2D characterGraphics =
                (Graphics2D) g.create();

        try {
            if (characterAngle != 0.0) {
                characterGraphics.rotate(
                    characterAngle, drawX, drawY);
            }

            if (state.characterSet == 0xF0) {
                char character =
                        EBCDIC.EBCDIC_TO_ASCII[codePoint];

                if (character != '\0' && state.color != null) {
                    characterGraphics.setColor(state.color);
                    characterGraphics.drawString(
                            String.valueOf(character), drawX, drawY);
                }

            } else if (state.characterSet >= 0x40
                    && state.characterSet <= 0xEF) {

                BufferedImage glyph = null;

                if (symbolSetRegistry != null) {
                    glyph = symbolSetRegistry.glyph(
                            (byte) state.characterSet,
                            codePoint);
                }

                if (glyph != null && state.color != null) {
                    characterGraphics.drawImage(
                            glyph, drawX, drawY, null);
                }
            }

        } finally {
            characterGraphics.dispose();
        }

        // Advance independently of character rotation.
        /*
        switch (state.characterDirection) {
            case 0x00:
            case 0x01:
                x += cellAdvance;
                break;

            case 0x02:
                y += cellAdvanceY;
                break;

            case 0x03:
                x -= cellAdvance;
                break;

            case 0x04:
                y -= cellAdvanceY;
                break;

            default:
                throw invalidOrder(order,
                        "Unsupported character direction");
        }
        */
        x += advanceX;
        y += advanceY;
    }

    state.x = (int) Math.round(x);
    state.y = (int) Math.round(y);
    state.hasCurrentPosition = true;
}

private static void appendAreaCoordinates(
        GraphicPictureParser.Order order,
        RenderState state) {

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

private static void appendAreaCoordinatesOld(
        GraphicPictureParser.Order order,
        RenderState state) {

    byte[] operands = order.getOperands();

    if (operands.length < 8 || (operands.length % 4) != 0) {
        throw invalidOrder(order, "Invalid area coordinate operands");
    }

    int x = coordinate(order, 0);
    int y = coordinate(order, 2);

    if (state.areaPath == null) {
        throw invalidOrder(order, "Area has no active path");
    }

    if (state.areaPath.getCurrentPoint() == null) {
        state.areaPath.moveTo(x, y);
    } else {
        state.areaPath.lineTo(x, y);
    }

    for (int offset = 4; offset < operands.length; offset += 4) {
        x = coordinate(order, offset);
        y = coordinate(order, offset + 2);

        state.areaPath.lineTo(x, y);
    }

    state.x = x;
    state.y = y;
    state.hasCurrentPosition = true;
}

    private static void renderCharacterStringOld(
        Graphics2D g,
        GraphicPictureParser.Order order,
        RenderState state,
        SymbolSetRegistry symbolSetRegistry,
        boolean atGivenPosition) {

    byte[] operands = order.getOperands();

    int offset = 0;
    int x;
    int y;

    if (atGivenPosition) {
        if (operands.length < 4) {
            throw invalidOrder(order,
                    "Character String-at-Given-Position requires coordinates");
        }

        x = coordinate(order, 0);
        y = coordinate(order, 2);
        offset = 4;
    } else {
        if (!state.hasCurrentPosition) {
            throw invalidOrder(order,
                    "Character String-at-Current-Position has no current position");
        }

        x = state.x;
        y = state.y;
    }

    if (offset >= operands.length) {
        throw invalidOrder(order, "Empty Character String");
    }

    if (state.characterSet == 0x00) {
        throw invalidOrder(order,
                "Drawing-default character set is not yet supported");
    }

    for (int i = offset; i < operands.length; i++) {

        int codePoint = operands[i] & 0xFF;

        BufferedImage glyph = null;

        if (state.characterSet == 0xF0) {
            char character = EBCDIC.EBCDIC_TO_ASCII[codePoint];

    

System.out.printf(
    "Character render: set=%02X code=%02X mapped=%04X "
        + "x=%d y=%d color=%s font=%s%n",
    state.characterSet,
    codePoint,
    (int) character,
    x,
    y,
    state.color,
    g.getFont()
);

            if (character != '\0' && state.color != null) {
                g.setColor(state.color);
                g.drawString(String.valueOf(character), x, y);
            }

            // No verified native character-cell advance yet.
            continue;
        }

        if (state.characterSet >= 0x40
                && state.characterSet <= 0xEF) {

            if (symbolSetRegistry != null) {
                glyph = symbolSetRegistry.glyph(
                        (byte) state.characterSet,
                        codePoint);
            }

            if (glyph == null) {
                continue;
            }

            if (state.color != null) {
                g.drawImage(glyph, x, y, null);
            }

            // No verified native character-cell advance yet.
        }
    }
}

	private static void beginImageAtGivenPosition(GraphicPictureParser.Order order, RenderState state) {

		byte[] operands = order.getOperands();

		if (operands.length != 10) {
			throw invalidOrder(order, "Invalid Begin Image operands");
		}

		int x = coordinate(order, 0);
		int y = coordinate(order, 2);
		int format = unsignedShort(operands, 4);
		int width = unsignedShort(operands, 6);
		int height = unsignedShort(operands, 8);

		beginImage(order, state, x, y, format, width, height);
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

		g.drawImage(image, state.imageX, state.imageY, null);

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

    int imageX = (int) Math.round(
            x * (WIDTH - 1) / 32767.0);

    // Native graphics Y increases upward; Java image Y increases downward.
    int imageY = HEIGHT - 1 - (int) Math.round(
            y * (HEIGHT - 1) / 32767.0);

    return new int[] { imageX, imageY };
}

	private static int[] transformCoordinateOld(int x, int y) {
		return new int[] { x, y };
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
            return Color.BLUE;          // DEBUG only!!!
			//return null;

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
	}
}
