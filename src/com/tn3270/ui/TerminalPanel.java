package com.tn3270.ui;

import static com.tn3270.constants.ProtocolConstants.CHARSET_APL;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

import com.tn3270.model.GddmFrameBuffer;
import com.tn3270.model.ScreenModel;
import com.tn3270.model.SymbolSetRegistry;

public class TerminalPanel extends JPanel implements Scrollable {

	private final ScreenModel screenModel;
	// Set by TN3270Session after construction; used by the LSS render path.
	private SymbolSetRegistry symbolSetRegistry;
	// GDDM raster framebuffer — set by TN3270Session, rendered as overlay.
	private GddmFrameBuffer gddmFrameBuffer;
	private volatile BufferedImage graphicPictureImage;
	private Font terminalFont;
	private int charWidth;
	private int charHeight;
	private int charAscent;
	private boolean isUpdatingSize = false;
	private boolean showCrosshair = false;

	// Selection State
	private int selectionStart = -1;
	private int selectionEnd = -1;
	private boolean selecting = false;

	public enum CursorStyle {
		BLOCK, UNDERSCORE, I_BEAM
	}

	private CursorStyle cursorStyle = CursorStyle.BLOCK;

	// NEW: Explicit Blink State
	private boolean blinkState = true;

	// Border color for scroll-back mode indication
	private Color borderColor = Color.GREEN;
	private boolean showBorder = false; // Only show border when debug mode is active

	// Optimization flags
	private boolean hasBlinkingText = false;
	private boolean cursorBlinkEnabled = true;

	private boolean paintingEnabled = true;

	// Optional: keep fields/layout consistent across paintComponent and mouse
	// mapping
	private static final double CELL_ASPECT = 9.0 / 15.0; // 0.6 (IBM 3279-3 9x15 pel ratio)
	// private static final double CELL_ASPECT = 9.0 / 12.0; // 0.6 (IBM 3279-2 9x12
	// pel ratio)

	private record LayoutMetrics(int cellW, int cellH, int ascent, int gridW, int gridH, int marginLeft, int marginTop,
			double scaleX, double scaleY) {
	}

	private LayoutMetrics computeLayout(int viewportW, int viewportH) {
		int cols = Math.max(1, screenModel.getCols());
		int rows = Math.max(1, screenModel.getRows());

		int baseW = (charWidth > 0) ? charWidth : 9;
		// int baseH = (charHeight > 0) ? charHeight : 15;
		int baseH = (charHeight > 0) ? charHeight : 12;
		int gridW = cols * baseW;
		int gridH = rows * baseH;

		int marginLeft = 0;
		int marginTop = 0;
		double scaleX = 1.0;
		double scaleY = 1.0;

		if (viewportW > 0 && viewportH > 0 && gridW > 0 && gridH > 0) {
			boolean closeEnoughW = Math.abs(viewportW - gridW) < (baseW * 2);
			boolean closeEnoughH = Math.abs(viewportH - gridH) < (baseH * 2);

			if (closeEnoughW && closeEnoughH) {
				// Preserve 9:15 cell proportions while filling the viewport
				double targetRatio = (double) viewportW / viewportH;
				double gridRatio = (double) gridW / gridH;
				if (targetRatio >= gridRatio) {
					scaleY = (double) viewportH / gridH;
					scaleX = scaleY;
					int scaledGridW = (int) Math.round(gridW * scaleX);
					if (viewportW > scaledGridW) {
						marginLeft = (viewportW - scaledGridW) / 2;
					}
				} else {
					scaleX = (double) viewportW / gridW;
					scaleY = scaleX;
					int scaledGridH = (int) Math.round(gridH * scaleY);
					if (viewportH > scaledGridH) {
						marginTop = (viewportH - scaledGridH) / 2;
					}
				}
			} else {
				if (viewportW > gridW) {
					marginLeft = (viewportW - gridW) / 2;
				}
				if (viewportH > gridH) {
					marginTop = (viewportH - gridH) / 2;
				}
			}
		}

		return new LayoutMetrics(baseW, baseH, charAscent, gridW, gridH, marginLeft, marginTop, scaleX, scaleY);
	}

	public TerminalPanel(ScreenModel model) {
		this.screenModel = model;

		// Smart Default Font Size
		int fontSize = 14;
		int cols = model.getCols();
		if (cols >= 160)
			fontSize = 9;
		else if (cols >= 132)
			fontSize = 11;

		this.terminalFont = new Font("Monospaced", Font.PLAIN, fontSize);

		setBackground(Color.BLACK);
		setForeground(Color.GREEN);
		setDoubleBuffered(true);
		setFocusable(true);

		// FIX: Disable Swing's TAB traversal so we can use TAB for 3270 navigation
		setFocusTraversalKeysEnabled(false);

		updateSize();

		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				requestFocusInWindow();
				if (SwingUtilities.isLeftMouseButton(e)) {
					int pos = screenPositionFromMouse(e.getX(), e.getY());
					if (pos >= 0) {
						selecting = true;
						selectionStart = pos;
						selectionEnd = pos;
						repaint();
					}
				}
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				selecting = false;
			}
		});

		addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseDragged(MouseEvent e) {
				if (selecting) {
					int pos = screenPositionFromMouse(e.getX(), e.getY());
					if (pos >= 0) {
						selectionEnd = pos;
						repaint();
					}
				}
			}
		});
	}

	// --- SCROLLABLE IMPLEMENTATION ---
	@Override
	public Dimension getPreferredScrollableViewportSize() {
		return getPreferredSize();
	}

	@Override
	public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
		return charHeight;
	}

	@Override
	public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
		return charHeight * 10;
	}

	/**
	 * Determines if the panel should force itself to match the Viewport width.
	 * 
	 * REGRESSION NOTE: SCROLLBARS VS BACKGROUND
	 * 
	 * The Fix: We return 'true' (track width) only if the viewport is wider than
	 * our content. This forces the JPanel to stretch and paint its black background
	 * over the entire JScrollPane area, preventing gray/white gaps from the
	 * ScrollPane peering through.
	 * 
	 * However, we must return 'false' if our content is WIDER than the viewport. If
	 * we returned true always, the JScrollPane would never show horizontal
	 * scrollbars because it would think the content fits perfectly.
	 */
	@Override
	public boolean getScrollableTracksViewportWidth() {
		// Only track width (stretch/center) if content fits. If content is huge, return
		// false to allow scrollbars.
		return getParent() instanceof JViewport && getParent().getWidth() >= getPreferredSize().width;
	}

	@Override
	public boolean getScrollableTracksViewportHeight() {
		return getParent() instanceof JViewport && getParent().getHeight() >= getPreferredSize().height;
	}

	public void setGraphicPictureImage(BufferedImage image) {
		this.graphicPictureImage = image;
		repaint();
	}

	public void clearGraphicPictureImage() {
		this.graphicPictureImage = null;
		repaint();
	}

	// --- AUTO-FIT LOGIC ---
	// "New" version s still broken
	public void fitToSizeNew(int availableWidth, int availableHeight) {
		if (availableWidth <= 0 || availableHeight <= 0 || screenModel == null)
			return;

		int cols = Math.max(1, screenModel.getCols());
		int rows = Math.max(1, screenModel.getRows());

		// Derive 9:15 cell dimensions that fit inside the available viewport
		/*
		 * int maxCellHByHeight = availableHeight / rows; int maxCellHByWidth = (int)
		 * Math.floor((availableWidth / (double) cols) / CELL_ASPECT); int targetCellH =
		 * Math.max(6, Math.min(maxCellHByHeight, maxCellHByWidth)); int targetCellW =
		 * Math.max(1, (int) Math.round(targetCellH * CELL_ASPECT));
		 */
		// 9:12
		int maxCellHByHeight = availableHeight / rows;
		int maxCellHByWidth = (int) Math.floor((availableWidth / (double) cols) / CELL_ASPECT);
		int targetCellH = Math.max(6, Math.min(maxCellHByHeight, maxCellHByWidth));
		int targetCellW = Math.max(1, (int) Math.round(targetCellH * CELL_ASPECT));

		// Pick the largest Monospaced font whose ascent/height fits inside the 9x15
		// cell
		int bestPt = 6;
		for (int pt = Math.min(72, targetCellH); pt >= 6; pt--) {
			Font candidate = new Font("Monospaced", Font.PLAIN, pt);
			FontMetrics fm = getFontMetrics(candidate);
			if (fm.getHeight() <= targetCellH && fm.charWidth('M') <= targetCellW) {
				bestPt = pt;
				break;
			}
		}

		Font chosen = new Font("Monospaced", Font.PLAIN, bestPt);
		FontMetrics fm = getFontMetrics(chosen);

		isUpdatingSize = true;
		try {
			this.terminalFont = chosen;
			super.setFont(chosen);
			this.charHeight = targetCellH;
			this.charWidth = targetCellW;
			this.charAscent = Math.min(fm.getAscent(), Math.max(1, targetCellH - Math.max(1, fm.getDescent())));
			setPreferredSize(new Dimension(cols * charWidth, rows * charHeight));
			revalidate();
			repaint();
		} finally {
			isUpdatingSize = false;
		}
	}

	public void fitToSize(int availableWidth, int availableHeight) {
		if (availableWidth <= 0 || availableHeight <= 0)
			return;

		int bestSize = 6;
		// Check down from a large size to find the first one that fits
		for (int s = 72; s >= 6; s--) {
			Font testFont = new Font("Monospaced", Font.PLAIN, s);
			FontMetrics fm = getFontMetrics(testFont);
			int totalW = fm.charWidth('M') * screenModel.getCols();
			int totalH = fm.getHeight() * screenModel.getRows();

			// Allow slight overflow for padding tolerance
			if (totalW <= availableWidth && totalH <= availableHeight) {
				bestSize = s;
				break;
			}
		}
		setFont(new Font("Monospaced", Font.PLAIN, bestSize));
	}

	// "New" version is still broken
	public void updateSizeNew() {
		if (isUpdatingSize || screenModel == null)
			return;
		isUpdatingSize = true;
		try {
			Font f = (terminalFont != null) ? terminalFont : getFont();
			if (f == null)
				return;
			FontMetrics fm = getFontMetrics(f);

			int baseH = Math.max(1, fm.getHeight());
			int baseW = Math.max(1, (int) Math.round(baseH * CELL_ASPECT));

			// If the font's advance width is wider than 9:15, step height up to keep
			// proportions
			int fmW = Math.max(1, fm.charWidth('M'));
			if (fmW > baseW) {
				baseW = fmW;
				baseH = Math.max(baseH, (int) Math.round(baseW / CELL_ASPECT));
			}

			this.charWidth = baseW;
			this.charHeight = baseH;
			this.charAscent = Math.min(fm.getAscent(), Math.max(1, baseH - Math.max(1, fm.getDescent())));

			int cols = screenModel.getCols();
			int rows = screenModel.getRows();
			setPreferredSize(new Dimension(cols * charWidth, rows * charHeight));
			revalidate();
			repaint();
		} finally {
			isUpdatingSize = false;
		}
	}

	public void updateSize() {
		if (isUpdatingSize || screenModel == null)
			return;
		isUpdatingSize = true;
		try {
			Font f = (terminalFont != null) ? terminalFont : getFont();
			if (f == null)
				return;
			FontMetrics fm = getFontMetrics(f);
			this.charWidth = fm.charWidth('M');
			this.charHeight = fm.getHeight();
			this.charAscent = fm.getAscent();
			int cols = screenModel.getCols();
			int rows = screenModel.getRows();

			// STRICT calculation for PreferredSize
			setPreferredSize(new Dimension(cols * charWidth, rows * charHeight));
			revalidate();
			repaint();
		} finally {
			isUpdatingSize = false;
		}
	}

	/**
	 * Enable or disable the debug border. Border only shows when debug mode is
	 * active.
	 * 
	 * @param show true to show border, false to hide
	 */
	public void setShowBorder(boolean show) {
		this.showBorder = show;
		repaint();
	}

	/**
	 * Check if border is currently visible.
	 * 
	 * @return true if border is shown
	 */
	public boolean isShowBorder() {
		return showBorder;
	}

	/**
	 * Set the border color for the terminal panel. Used to indicate scroll-back
	 * mode (red) vs. live mode (green).
	 * 
	 * @param color The color for the border
	 */
	public void setBorderColor(Color color) {
		this.borderColor = color;
		repaint();
	}

	/**
	 * Get the current border color.
	 * 
	 * @return The current border color
	 */
	public Color getBorderColor() {
		return borderColor;
	}

	@Override
	public void setFont(Font f) {
		super.setFont(f);
		this.terminalFont = f;
		updateSize();
	}

	/** Wires the Loadable Symbol Set registry into the renderer. */
	public void setSymbolSetRegistry(SymbolSetRegistry registry) {
		this.symbolSetRegistry = registry;
	}

	public SymbolSetRegistry getSymbolSetRegistry() {
		return symbolSetRegistry;
	}

	/** Wires the GDDM raster framebuffer into the renderer. */
	public void setGddmFrameBuffer(GddmFrameBuffer fb) {
		this.gddmFrameBuffer = fb;
	}

	public void setShowCrosshair(boolean b) {
		this.showCrosshair = b;
		repaint();
	}

	public void setPaintingEnabled(boolean b) {
		this.paintingEnabled = b;
		if (b)
			repaint(); // Force a refresh when re-enabling
	}

	public int getCellWidth() {
		return charWidth > 0 ? charWidth : 8;
	}

	public int getCellHeight() {
		return charHeight > 0 ? charHeight : 14;
	}

	public void setHasBlinkingText(boolean hasBlink) {
		this.hasBlinkingText = hasBlink;
	}

	public void setCursorBlinkEnabled(boolean enabled) {
		this.cursorBlinkEnabled = enabled;
	}

	public boolean isShowCrosshair() {
		return showCrosshair;
	}

	// NEW: Method called by the Timer
	/*
	 * public void toggleBlink() { this.blinkState = !this.blinkState; repaint(); }
	 */
	public void toggleBlink() {
		this.blinkState = !this.blinkState;

		// 1. If text is blinking, we must repaint the whole screen
		// (or iterate to find specific chars, but full repaint is safer for text)
		if (hasBlinkingText) {
			repaint();
			return;
		}

		// 2. If only the cursor needs to blink:
		// We only repaint if the feature is enabled, the keyboard is unlocked,
		// and the window actually has focus.
		if (cursorBlinkEnabled && !screenModel.isKeyboardLocked() && hasFocus()) {
			repaint();
		}

		// If neither condition is met, this method finishes instantly
		// without triggering the expensive Swing painting machinery.
	}

	/**
	 * Paints the terminal characters.
	 * 
	 * REGRESSION NOTE: SMART SCALING / BLACK BANDS This method includes logic to
	 * eliminate the "Black Bands" (unused viewport background) caused by integer
	 * math (e.g., Window Width 1000px / Char Width 9px = Remainder 10px).
	 * 
	 * Strategy: 1. Calculate the exact pixel width of the character grid (cols *
	 * charWidth). 2. Compare it to the Panel width. 3. 'closeEnoughWidth': If the
	 * difference is small (< 2 chars), we assume the intent is "Auto-Fit". We use
	 * Graphics2D.scale() to stretch the grid to the edges. 4. If the difference is
	 * large, we assume "Manual Mode" (User wants a small font). We DISABLE scaling
	 * and CENTER the grid using calculated margins.
	 */
	@Override
	/**
	 * Paints the terminal characters.
	 * 
	 * REGRESSION NOTE: SMART SCALING / BLACK BANDS This method includes logic to
	 * eliminate the "Black Bands" (unused viewport background) caused by integer
	 * math (e.g., Window Width 1000px / Char Width 9px = Remainder 10px).
	 * 
	 * Strategy: 1. Calculate the exact pixel width of the character grid (cols *
	 * charWidth). 2. Compare it to the Panel width. 3. 'closeEnoughWidth': If the
	 * difference is small (< 2 chars), we assume the intent is "Auto-Fit". We use
	 * Graphics2D.scale() to stretch the grid to the edges. 4. If the difference is
	 * large, we assume "Manual Mode" (User wants a small font). We DISABLE scaling
	 * and CENTER the grid using calculated margins.
	 */
	// @Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		if (screenModel == null)
			return;
		if (!paintingEnabled)
			return; // Skip painting if frozen

		Graphics2D g2d = (Graphics2D) g;
		g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		LayoutMetrics layout = computeLayout(getWidth(), getHeight()); // 12/21/26
		int cols = screenModel.getCols();
		int rows = screenModel.getRows();
		int gridWidth = cols * charWidth;
		int gridHeight = rows * charHeight;

		double scaleX = 1.0;
		double scaleY = 1.0;
		int marginLeft = 0;
		int marginTop = 0;

		int w = getWidth();
		int h = getHeight();

		// SMART SCALING:
		// If content is roughly the same size as viewport (Auto-Fit), stretch to kill
		// bands.
		// If content is significantly smaller/larger (Manual), Center or Clip.
		boolean closeEnoughWidth = Math.abs(w - gridWidth) < (charWidth * 2);
		boolean closeEnoughHeight = Math.abs(h - gridHeight) < (charHeight * 2);

		if (gridWidth > 0 && gridHeight > 0 && closeEnoughWidth && closeEnoughHeight) {
			scaleX = (double) w / (double) gridWidth;
			scaleY = (double) h / (double) gridHeight;
		} else {
			// Manual Mode: Center content if smaller than viewport
			if (w > gridWidth)
				marginLeft = (w - gridWidth) / 2;
			if (h > gridHeight)
				marginTop = (h - gridHeight) / 2;
		}

		java.awt.geom.AffineTransform oldTransform = g2d.getTransform();
		// New "layout" stuff is still broken
		/*
		 * if (layout.marginLeft() != 0 || layout.marginTop() != 0) {
		 * g2d.translate(layout.marginLeft(), layout.marginTop()); } if (layout.scaleX()
		 * != 1.0 || layout.scaleY() != 1.0) { g2d.scale(layout.scaleX(),
		 * layout.scaleY()); }
		 */
		if (scaleX != 1.0 || scaleY != 1.0) {
			g2d.scale(scaleX, scaleY);
		}

		g2d.setFont(terminalFont);

		char[] buffer = screenModel.getBuffer();
		byte[] attr = screenModel.getAttributes();
		byte[] extColors = screenModel.getExtendedColors();
		byte[] highlight = screenModel.getHighlight();
		byte[] charsets = screenModel.getCharsets();
		Color[] palette = screenModel.getPalette();

		boolean blinkVisible = this.blinkState;

		// Loadable-symbol-set glyphs are collected at native glyph resolution and
		// stretched over the grid once (like the GDDM overlay). Scaling each 9x12
		// glyph separately into an 8x17 cell drops/doubles pel rows and columns at
		// every cell boundary, which shows as a grid of faint lines.
		java.awt.image.BufferedImage lssImg = null;
		int lssGW = 0, lssGH = 0;

		for (int row = 0; row < rows; row++) {
			for (int col = 0; col < cols; col++) {
				int pos = row * cols + col;
				if (pos >= buffer.length)
					break;

				char c = buffer[pos];
				boolean isAttrByte = screenModel.isFieldStart(pos);

				if (isAttrByte)
					c = ' ';
				if (c == '\0')
					c = ' ';

				byte cs = charsets[pos];
				boolean isAPL = (cs == CHARSET_APL);

				Color fg = getForeground();
				Color bg = getBackground();
				boolean reverse = false;
				boolean underscore = false;
				boolean isHidden = false;

				int fieldStart = screenModel.findFieldStart(pos);
				byte a = (fieldStart >= 0) ? attr[fieldStart] : 0;

				if ((a & 0x0C) == 0x0C) {
					isHidden = true;
					c = ' ';
				}

				/*
				 * http://www-01.ibm.com/support/knowledgecenter/SSGMGV_3.1.0/com.ibm.cics.
				 * ts31.doc/dfhp3/dfhp3at.htm%23dfhp3at
				 * 
				 * Some terminals support base color without, or in addition to, the extended
				 * colors included in the extended attributes. There is a mode switch on the
				 * front of such a terminal, allowing the operator to select base or default
				 * color. Default color shows characters in green unless field attributes
				 * specify bright intensity, in which case they are white. In base color mode,
				 * the protection and intensity bits are used in combination to select among
				 * four colors: normally white, red, blue, and green; the protection bits retain
				 * their protection functions as well as determining color. (If you use extended
				 * color, rather than base color, for 3270 terminals, note that you cannot
				 * specify "white" as a color. You need to specify "neutral", which is displayed
				 * as white on a terminal.)
				 * 
				 */
				/*
				 * if (charColor > 0 && charColor < palette.length) { // Character has explicit
				 * SA color - USE IT, no overrides based on basic attributes fg =
				 * palette[charColor];
				 * 
				 * } else if (fieldStart >= 0) { int fieldColor = extColors[fieldStart] & 0xFF;
				 * if (fieldColor > 0 && fieldColor < palette.length) { // Field has explicit
				 * color - USE IT fg = palette[fieldColor]; } else { // No explicit colors - use
				 * basic attribute to determine color boolean prot = (a & 0x20) != 0; boolean
				 * high = (a & 0x08) != 0;
				 * 
				 * fg = high ? (prot ? palette[7] : palette[2]) : (prot ? palette[5] :
				 * palette[4]); } }
				 */
				if (!isHidden) {
					// x20 = protected
					// x10 = numeric
					// x08 = high intensity
					// x04 = low
					// Unprotected, normal intensity Green = x04
					// Unprotected, intensified Red = x08
					// Protected, normal intensity Blue = x20 + x04 prot &&
					// Protected, intensified White = x20 + x08 prot && high
					int charColor = extColors[pos] & 0xFF;

					// 1. Calculate Base Attributes
					boolean numeric = (a & 0x10) != 0;
					boolean prot = (a & 0x20) != 0;
					boolean high = (a & 0x08) != 0;

					boolean isVerticalBar = (c == '¦' || c == '|');

					// 2. Base Color
					Color baseFg = high ? (prot ? palette[7] : palette[2]) : (prot ? palette[5] : palette[4]);

					// 3. Final Decision
					if (charColor > 0 && charColor < palette.length) {
						// --- CASE A: Explicit Character Color (SA Order) ---
						// "RECALL" hits this. Host set explicit Blue. We trust it.
						fg = palette[charColor];

					} else if (fieldStart >= 0) {
						// --- CASE B: Inherited Field Color ---
						int fieldColor = extColors[fieldStart] & 0xFF;

						if (fieldColor > 0 && fieldColor < palette.length) {
							// Bars hit this. They inherit Blue.
							// Since they are Inherited + Prot + Num, we apply the override.
							if (fieldColor == 1 && prot && numeric && isVerticalBar) {
								// if (fieldColor == 1 && prot && numeric && high) {
								fg = palette[6]; // Force Yellow
								// System.out.println(String.format("Forcing char '%c' at pos=%d num=%s prot=%s
								// high=%s", c, pos, numeric, prot, high));
							} else {
								fg = palette[fieldColor];
							}
						} else {
							// --- CASE C: Standard Attributes ---
							fg = baseFg;
						}
					} else {
						fg = baseFg;
					}

					// System.out.println("Pos: " + pos + ", Color attribute: " + charColor + ",
					// Rendered color: " + fg + " (Base color " + baseFg +")");
					// System.out.println(String.format("Writing char '%c' at pos=%d Color
					// attribute: %s Rendered color: %s (Base color: %s)", c, pos, charColor, fg,
					// baseFg));
					// Handle highlighting
					int hl = highlight[pos] & 0xFF;
					if (hl == 0 && fieldStart >= 0)
						// hl = highlight[fieldStart];
						hl = highlight[fieldStart] & 0xFF;
					if (hl == 0xF1 && !blinkVisible)
						c = ' ';
					if (hl == 0xF2)
						reverse = true;
					if (hl == 0xF4)
						underscore = true;

					// If this is the attribute byte itself, do not apply visuals to it
					if (isAttrByte) {
						underscore = false;
						reverse = false;
					}

					// DEBUG: Log vertical bar colors
					/*
					 * if (c == '¦' && row >= 5 && row <= 12) { System.out.println(String.format(
					 * "Bar at pos %d (row %d, col %d): charColor=%d fieldStart=%d fieldColor=%d prot=%b numeric=%b high=%b finalColor=%s"
					 * , pos, row, col, charColor, fieldStart, (fieldStart >= 0 ?
					 * extColors[fieldStart] & 0xFF : -1), (a & 0x20) != 0, (a & 0x10) != 0, (a &
					 * 0x08) != 0, fg.toString() )); }
					 */
				}

				// 3270 format-control characters have distinct private-use markers
				// in the presentation-space buffer. Translate only for display.
				boolean overscoreControl = false;
				if (!isAttrByte && !isHidden) {
					switch (c) {
					case '\uE000': // SUB: solid circle
						c = '\u25CF';
						break;
					case '\uE001': // DUP: overscore asterisk
						c = '*';
						overscoreControl = true;
						break;
					case '\uE002': // FM: overscore semicolon
						c = ';';
						overscoreControl = true;
						break;
					case '\uE003': // FF
					case '\uE004': // CR
					case '\uE005': // NL
					case '\uE006': // EM
					case '\uE007': // EO
						c = ' ';
						break;
					default:
						break;
					}
				}

				if (isPosSelected(pos)) {
					fg = Color.WHITE;
					bg = new Color(0, 120, 215);
					reverse = false;
				}

				int x = marginLeft + (col * charWidth);
				int y = marginTop + (row * charHeight);

				if (reverse) {
					Color tmp = fg;
					fg = bg;
					bg = tmp;
				}

				// --- GDDM raster cell: suppress ALL terminal rendering for this cell ---
				// Must be checked before background fill and drawString; a white SA COLOR on
				// GDDM cells would otherwise paint a white rectangle that bleeds through the
				// transparent parts of the GDDM overlay.
				// Only the GDDM sets (E4/E5/E7) are skipped: the frame buffer keeps its content
				// after an Erase Write, and other loadable sets (LSS) must still be drawn.
				if (GddmFrameBuffer.isGddmCharset(cs & 0xFF) && gddmFrameBuffer != null
						&& gddmFrameBuffer.hasContent()) {
					continue;
				}

				if (!bg.equals(getBackground())) {
					g2d.setColor(bg);
					g2d.fillRect(x, y, charWidth, charHeight);
				}

				g2d.setColor(fg);

				// Display vertical bars as tall lines
				// Not for loadable-set cells: code 4F/6A there is a glyph, not a bar.
				if ((cs == 0 || cs == CHARSET_APL) && (c == '|' || c == '\u2502' || c == '¦')) {
					int centerX = x + (charWidth / 2);
					int barWidth = Math.max(1, charWidth / 5);
					g2d.fillRect(centerX - barWidth / 2, y, barWidth, charHeight);
					continue; // Skip standard string drawing
				}

				// --- Loadable Symbol Set render path ---
				// If the cell's charset is a loadable set and a glyph has been stored for
				// this code point, blit the bitmap rather than drawing a font glyph.
				// cs != 0 guards against hitting the registry on every default-set cell.
				if (cs != 0 && cs != CHARSET_APL && symbolSetRegistry != null) {
					// buffer[pos] holds the Unicode char after EBCDIC translation;
					// we need the original EBCDIC code point for the glyph lookup.
					// rawCodes[] is the parallel pre-translation byte array.
					byte[] rawCodes = screenModel.getRawCodes();
					int codePoint = (rawCodes != null) ? (rawCodes[pos] & 0xFF) : -1;
					java.awt.image.BufferedImage glyph = (codePoint >= 0) ? symbolSetRegistry.glyph(cs, codePoint)
							: null;

					if (glyph != null) {
						if (lssImg == null) {
							lssGW = glyph.getWidth();
							lssGH = glyph.getHeight();
							lssImg = new java.awt.image.BufferedImage(cols * lssGW, rows * lssGH,
									java.awt.image.BufferedImage.TYPE_INT_ARGB);
						}
						int argb = fg.getRGB() | 0xFF000000;
						int gw = Math.min(lssGW, glyph.getWidth());
						int gh = Math.min(lssGH, glyph.getHeight());
						// A triple-plane glyph shown in neutral (F7) takes each pel's colour from its
						// planes
						// (GA33-3056-0 ch.7); in any other colour it is the planes ORed, drawn in fg
						// below.
						java.awt.image.BufferedImage[] planes = null;
						if (!isPosSelected(pos)) {
							int effColor = extColors[pos] & 0xFF;
							if (effColor == 0 && fieldStart >= 0)
								effColor = extColors[fieldStart] & 0xFF;
							if (effColor == 7)
								planes = symbolSetRegistry.planeGlyphs(cs, codePoint);
						}
						if (planes != null) {
							int dark = getBackground().getRGB() | 0xFF000000;
							for (int gy = 0; gy < gh; gy++)
								for (int gx = 0; gx < gw; gx++) {
									int rgb = SymbolSetRegistry.planeRgb(planes, gx, gy, reverse);
									if (rgb != 0)
										lssImg.setRGB(col * lssGW + gx, row * lssGH + gy, 0xFF000000 | rgb);
									else if (reverse)
										lssImg.setRGB(col * lssGW + gx, row * lssGH + gy, dark);
								}
						} else {
							for (int gy = 0; gy < gh; gy++)
								for (int gx = 0; gx < gw; gx++)
									if ((glyph.getRGB(gx, gy) >>> 24) != 0)
										lssImg.setRGB(col * lssGW + gx, row * lssGH + gy, argb);
						}
						if (overscoreControl)
							g2d.fillRect(x, y + 1, charWidth, 1);
						if (underscore && !isHidden)
							g2d.fillRect(x, y + charHeight - 1, charWidth, 1);
						continue; // cell fully rendered — skip font path
					}
					// glyph == null: code point not loaded — fall through to font path
				}

				// Draw the character. DUP and FM carry an overbar in the
				// 3270 character presentation.
				g2d.drawString(String.valueOf(c), x, y + charAscent);
				if (overscoreControl) {
					g2d.fillRect(x, y + 1, charWidth, 1);
				}

				// System.out.println(String.format("Writing char '%c' at pos=%d Color
				// attribute: %s Rendered color: %s(Base color: %s)", c, pos, charColor, fg.
				// baseFg));

				if (underscore && !isHidden) {
					g2d.fillRect(x, y + charHeight - 1, charWidth, 1);
				}
			}
		}

		if (lssImg != null) {
			Object prevInterp = g2d.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
			g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2d.drawImage(lssImg, marginLeft, marginTop, marginLeft + cols * charWidth, marginTop + rows * charHeight,
					0, 0, lssImg.getWidth(), lssImg.getHeight(), null);
			if (prevInterp != null)
				g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, prevInterp);
			else
				g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
						RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		}

		// 4b. DRAW GDDM RASTER OVERLAY (over character cells, under cursor)
		// render() produces a cols*charWidth × rows*charHeightNoLeading ARGB image.
		// charHeightNoLeading = ascent+descent (no leading) so GLYPH_H=14 rows map 1:1
		// at a 14pt Monospaced font where getHeight()=17 but ascent+descent=14.
		// GDDM cells have opaque pixels; non-GDDM cells are fully transparent
		// (alpha=0).
		// We draw it 1:1 in logical coordinates; the g2d auto-fit scale handles final
		// stretch.
		if (gddmFrameBuffer != null && gddmFrameBuffer.hasContent()) {
			byte[] rawCodes = screenModel.getRawCodes();
			// render() produces a cols*GLYPH_W × rows*GLYPH_H image at native glyph
			// resolution.
			// We scale it to cols*charWidth × rows*charHeight when drawing.
			java.awt.image.BufferedImage gddmImg = gddmFrameBuffer.render(rows, cols, charsets, rawCodes, extColors);
			int dstW = cols * charWidth;
			int dstH = rows * charHeight;
			// Scale the native-resolution image to screen cell dimensions with bilinear
			// filtering.
			Object prevInterp = g2d.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
			g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2d.drawImage(gddmImg, marginLeft, marginTop, marginLeft + dstW, marginTop + dstH, 0, 0, gddmImg.getWidth(),
					gddmImg.getHeight(), null);
			if (prevInterp != null)
				g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, prevInterp);
			else
				g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
						RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		}

		// Native 3179-G Graphic Picture overlay.
		BufferedImage graphicImage = graphicPictureImage;

		if (graphicImage != null) {
			int destWidth = cols * charWidth;
			int destHeight = rows * charHeight;

			double imageScale = Math.min((double) destWidth / graphicImage.getWidth(),
					(double) destHeight / graphicImage.getHeight());

			int drawWidth = (int) Math.round(graphicImage.getWidth() * imageScale);
			int drawHeight = (int) Math.round(graphicImage.getHeight() * imageScale);

			int drawX = marginLeft + (destWidth - drawWidth) / 2;
			int drawY = marginTop + (destHeight - drawHeight) / 2;

			g2d.drawImage(graphicImage, drawX, drawY, drawWidth, drawHeight, null);
		}

		// 5. DRAW CURSOR & CROSSHAIR
		if (!screenModel.isKeyboardLocked() && hasFocus()) {
			int cPos = screenModel.getCursorPos();
			if (cPos >= 0 && cPos < buffer.length) {
				int cRow = cPos / cols;
				int cCol = cPos % cols;
				int cx = marginLeft + (cCol * charWidth);
				int cy = marginTop + (cRow * charHeight);

				// --- CROSSHAIR LOGIC ---
				if (showCrosshair) {
					Color cc = screenModel.getCursorColor();
					g2d.setColor(new Color(cc.getRed(), cc.getGreen(), cc.getBlue(), 40));

					int midX = cx + (charWidth / 2);
					int midY = cy + (charHeight / 2);

					g2d.drawLine(0, midY, getWidth(), midY);
					g2d.drawLine(midX, 0, midX, getHeight());
				}

				// --- CURSOR DRAWING LOGIC ---
				if (!cursorBlinkEnabled || blinkState) {
					g2d.setColor(screenModel.getCursorColor());

					if (cursorStyle == CursorStyle.BLOCK) {
						g2d.setXORMode(getBackground());
						g2d.fillRect(cx, cy, charWidth, charHeight);
						g2d.setPaintMode();
					} else if (cursorStyle == CursorStyle.UNDERSCORE) {
						g2d.fillRect(cx, cy + charHeight - 2, charWidth, 2);
					} else {
						g2d.fillRect(cx, cy, 2, charHeight);
					}
				}
			}
		}

		g2d.setTransform(oldTransform);

		// === DRAW BORDER (only when debug mode is active) ===
		if (showBorder) {
			drawBorder(g);
		}
	}

	/**
	 * Draw a rounded border around the terminal. Border color changes based on
	 * mode: GREEN = live, RED = scroll-back.
	 */
	private void drawBorder(Graphics g) {
		Graphics2D g2d = (Graphics2D) g.create();
		try {
			// Enable anti-aliasing for smooth rounded corners
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			// Set border color
			g2d.setColor(borderColor);

			// Border parameters
			int borderWidth = 2;
			int radius = 8;
			int inset = borderWidth / 2;

			// Draw rounded rectangle border
			g2d.setStroke(new BasicStroke(borderWidth));
			g2d.drawRoundRect(inset, inset, getWidth() - borderWidth - 1, getHeight() - borderWidth - 1, radius,
					radius);
		} finally {
			g2d.dispose();
		}
	}

	protected void paintComponentWorks(Graphics g) {
		super.paintComponent(g);
		if (screenModel == null)
			return;
		if (!paintingEnabled)
			return; // Skip painting if frozen

		Graphics2D g2d = (Graphics2D) g;
		g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		int cols = screenModel.getCols();
		int rows = screenModel.getRows();
		int gridWidth = cols * charWidth;
		int gridHeight = rows * charHeight;

		double scaleX = 1.0;
		double scaleY = 1.0;
		int marginLeft = 0;
		int marginTop = 0;

		int w = getWidth();
		int h = getHeight();

		// SMART SCALING:
		// If content is roughly the same size as viewport (Auto-Fit), stretch to kill
		// bands.
		// If content is significantly smaller/larger (Manual), Center or Clip.
		boolean closeEnoughWidth = Math.abs(w - gridWidth) < (charWidth * 2);
		boolean closeEnoughHeight = Math.abs(h - gridHeight) < (charHeight * 2);

		if (gridWidth > 0 && gridHeight > 0 && closeEnoughWidth && closeEnoughHeight) {
			scaleX = (double) w / (double) gridWidth;
			scaleY = (double) h / (double) gridHeight;
		} else {
			// Manual Mode: Center content if smaller than viewport
			if (w > gridWidth)
				marginLeft = (w - gridWidth) / 2;
			if (h > gridHeight)
				marginTop = (h - gridHeight) / 2;
		}

		java.awt.geom.AffineTransform oldTransform = g2d.getTransform();
		if (scaleX != 1.0 || scaleY != 1.0) {
			g2d.scale(scaleX, scaleY);
		}

		g2d.setFont(terminalFont);

		char[] buffer = screenModel.getBuffer();
		byte[] attr = screenModel.getAttributes();
		byte[] extColors = screenModel.getExtendedColors();
		byte[] highlight = screenModel.getHighlight();
		byte[] charsets = screenModel.getCharsets(); // NEW: Get Charset Array
		Color[] palette = screenModel.getPalette();

		// boolean blinkVisible = (System.currentTimeMillis() / 500) % 2 == 0;
		boolean blinkVisible = this.blinkState;

		for (int row = 0; row < rows; row++) {
			for (int col = 0; col < cols; col++) {
				int pos = row * cols + col;
				if (pos >= buffer.length)
					break;

				char c = buffer[pos];
				// byte charset = screenModel.getCharset(pos); // Get the context
				// byte charset = charsets[pos];
				// if (screenModel.isFieldStart(pos)) c = ' ';
				boolean isAttrByte = screenModel.isFieldStart(pos);

				if (isAttrByte)
					c = ' ';
				if (c == '\0')
					c = ' ';

				// --- NEW: APL/Charset Mapping ---
				// If the charset for this position indicates APL (0xF1),
				// we assume 'c' already holds the correct mapped char from processOrders
				// (e.g. \u2502). We use this flag for custom rendering logic.
				byte cs = charsets[pos];
				boolean isAPL = (cs == CHARSET_APL);

				Color fg = getForeground();
				Color bg = getBackground();
				boolean reverse = false;
				boolean underscore = false;
				boolean isHidden = false;

				int fieldStart = screenModel.findFieldStart(pos);
				byte a = (fieldStart >= 0) ? attr[fieldStart] : 0;

				if ((a & 0x0C) == 0x0C) {
					isHidden = true;
					c = ' ';
				}

				if (!isHidden) {
					// Handle signed bytes properly by masking with 0xFF
					int charColor = extColors[pos] & 0xFF;
					if (charColor > 0 && charColor < palette.length) {
						fg = palette[extColors[pos]];
					} else if (fieldStart >= 0) {
						int fieldColor = extColors[fieldStart] & 0xFF;
						if (fieldColor > 0 && fieldColor < palette.length)
							fg = palette[fieldColor];
						else {
							boolean high = (a & 0x08) != 0;
							boolean prot = (a & 0x20) != 0;
							if (prot && high)
								fg = palette[7];
							else if (prot)
								fg = palette[5];
							else if (high)
								fg = palette[2];
							else
								fg = palette[4];
						}
					}

					// FIX: HANDLE SIGNED BYTES
					// Java bytes are signed (-128 to 127). 0xF1 becomes -15.
					// We must mask with 0xFF to compare correctly with integer literals like 0xF1.
					int hl = highlight[pos] & 0xFF;
					if (hl == 0 && fieldStart >= 0)
						hl = highlight[fieldStart];

					// FIX: Use the class field blinkVisible
					if (hl == 0xF1 && !blinkVisible)
						c = ' ';
					if (hl == 0xF2)
						reverse = true;
					if (hl == 0xF4)
						underscore = true;

					// If this is the attribute byte itself, do not apply visuals to it
					if (isAttrByte) {
						underscore = false;
						reverse = false;
						// Note: We don't disable blink here because 'c' is already ' ',
						// blinking a space is invisible anyway.
					}
				}

				if (isPosSelected(pos)) {
					fg = Color.WHITE;
					bg = new Color(0, 120, 215);
					reverse = false;
				}

				int x = marginLeft + (col * charWidth);
				int y = marginTop + (row * charHeight);

				if (reverse) {
					Color tmp = fg;
					fg = bg;
					bg = tmp;
				}

				if (!bg.equals(getBackground())) {
					g2d.setColor(bg);
					g2d.fillRect(x, y, charWidth, charHeight);
				}

				// -----------------------------------------------------------------------------
				// IBM PCOMM COMPATIBILITY FIX: "SMART BLUE" REMAPPING
				// -----------------------------------------------------------------------------
				// Problem: The 3270 "Blue" color (0xF1) is often illegible on black
				// backgrounds.
				// Host applications (like CMS/ISPF) often define "Protected" fields (labels)
				// with "Blue" extended color, but also set the "High Intensity" basic
				// attribute.
				//
				// Architecture vs. Reality:
				// - 3270 Arch (GA23-0059): Extended Color (Blue) takes precedence. Result: Dark
				// Blue.
				// - IBM PCOMM Behavior: Detects "Protected + Blue" (and often High Intensity)
				// and dynamically remaps it to Yellow (or White) to ensure the text is
				// readable.
				// This is effectively a legacy fallback to 3278 (Monochrome) logic where
				// "Protected High Intensity" = White/Yellow.
				//
				// Logic:
				// If (Extended Color == Blue) AND (Basic Attribute == Protected):
				// Force Color = Yellow (Palette Index 6)
				//
				// Reference:
				// IBM Personal Communications User's Guide > Changing Colors > Attribute Colors
				// https://www.ibm.com/docs/en/pcomm/14.0?topic=colors-changing
				// -----------------------------------------------------------------------------

				//
				// PCOMM "SMART BLUE" LOGIC:
				// We map Extended Blue (F1) to Yellow ONLY if the field is:
				// 1. Protected (0x20)
				// 2. Numeric (0x10) <-- The critical differentiator
				//
				// Evidence:
				// - FILELIST headers (0x60 = Prot + Alpha) -> Display BLUE (Standard)
				// - ISPF/CMS Labels (0xF0 = Prot + Num) -> Display YELLOW (Remapped)
				//

				// 1. Get the color stored for this character
				byte colorCode = extColors[pos];

				// 2. Resolve default RGB from palette
				// Color fgColor = screenModel.getPalette()[colorCode & 0x07];

				// 3. PCOMM COMPATIBILITY FIX
				// Only affects BLUE (F1) text. (0xF1 must be normalized to 0x01)
				// if (colorCode == (byte)0xF1) {
				if (colorCode == (byte) 0x01) {
					// Find the field attribute to see if it is Protected
					int fieldStartPos = -1;
					int size = screenModel.getSize();

					// Scan backwards to find the attribute byte
					for (int offset = 0; offset < size; offset++) {
						int probe = (pos - offset + size) % size;
						if (screenModel.isFieldStart(probe)) {
							fieldStartPos = probe;
							break;
						}
					}

					if (fieldStartPos != -1) {
						byte fieldAttribute = attr[fieldStartPos];

						// PCOMM LOGIC REFINED:
						// Only remap to Yellow if it is PROTECTED (0x20) AND HIGH INTENSITY (0x08).
						// 0x60 (Prot, Normal) -> Stays Blue (FILELIST header)
						// 0xF0 (Prot, High) -> Becomes Yellow (RECALL label)

						boolean isProtected = (fieldAttribute & 0x20) != 0;
						boolean isNumeric = (fieldAttribute & 0x10) != 0;

						// Map "Protected Numeric Blue" to Yellow
						if (isProtected && isNumeric) {
							fg = screenModel.getPalette()[6]; // Yellow
							System.out.println("TerminalPanel: Fudged 'Protected Numeric Blue' to Yellow");
						}
					}
				}
				// temp 11/11/26
				// Generic Field-Level Semantic Remapping
				if (fieldStart >= 0) {
					int fieldColor = extColors[fieldStart] & 0xFF;
					byte fieldAttribute = attr[fieldStart];

					boolean isProtected = (fieldAttribute & 0x20) != 0;
					boolean isHighIntensity = (fieldAttribute & 0x08) != 0;
					boolean isNumeric = (fieldAttribute & 0x10) != 0;

					if (fieldColor == 1) { // Extended Blue (0xF1)
						// Generic rule: If a field is protected and flagged for high
						// visibility/structure
						// (e.g., protected + high intensity or protected + numeric UI fields),
						// elevate it to a legible contrast color (Yellow or White) rather than dark
						// blue.
						if (isProtected && (isHighIntensity || isNumeric)) {
							fg = palette[6]; // Yellow (or palette[7] for White)
							System.out.println("TerminalPanel: Changed color to Yellow");
						} else {
							fg = palette[fieldColor];
							System.out.printf("TerminalPanel: Changed color to %02x (fieldColor was Blue)", fg);
						}
					} else if (fieldColor > 0 && fieldColor < palette.length) {
						fg = palette[fieldColor];
						System.out.printf("TerminalPanel: Changed color to %02x", fg);
						// } else {
						// fg = baseFg;
					}
				}

				g2d.setColor(fg);
				// g2d.drawString(String.valueOf(c), x, y + charAscent);

				// new
				// If it's a pipe AND we are in APL context, make it tall
				// if (c == '|' && isAPL) {
				if (c == '|' || c == '\u2502' || c == '¦') { // Just display vertical bars as "tall", no matter what
					/*
					 * // OPTION A: Swap to Unicode Box Drawing char // (Simplest, assumes font
					 * supports U+2502) // c = '\u2502';
					 * 
					 * // OPTION B: Manual Drawing (If you want "Continuous" lines) // If you want
					 * lines to touch exactly, fonts often leave gaps. // You can draw a line
					 * manually:
					 * 
					 * // int cx = col * charWidth; // int cy = row * charHeight; g2d.setColor(fg);
					 * // Use current foreground
					 * 
					 * // FIX: Use 'x' and 'y' (which include margins), not raw col/row calcs int
					 * centerX = x + (charWidth / 2);
					 * 
					 * // Draw line down the exact center, full height g2d.drawLine(centerX, y,
					 * centerX, y + charHeight);
					 * 
					 * // Draw line down the exact center // g2d.drawLine(cx + charWidth/2, cy, cx +
					 * charWidth/2, cy + charHeight); continue; // Skip standard string drawing
					 */
					g2d.setColor(fg);

					int centerX = x + (charWidth / 2);

					// Define thickness (2 pixels is usually perfect for a solid look)
					// Note: Since we are using g2d.scale() earlier, this 2 will
					// automatically scale up on High-DPI screens.
					int barWidth = 2;

					// Calculate start X to center the bar
					int barX = centerX - (barWidth / 2);

					// Draw full height rectangle
					g2d.fillRect(barX, y, barWidth, charHeight);

					continue; // Skip standard string drawing
				}

				// Draw the character
				g2d.drawString(String.valueOf(c), x, y + charAscent);
				// new
				// --- NEW: Custom Rendering for APL Vertical Bar ---
				// If it's the Box Drawings Vertical (\u2502), draw a manual line
				// to ensure it connects vertically without font gaps.
				/*
				 * if (c == '\u2502' || c == '|') { // Calculate center of cell int centerX = x
				 * + (charWidth / 2); // Draw full height (y to y+height) g2d.drawLine(centerX,
				 * y, centerX, y + charHeight); } else { g2d.drawString(String.valueOf(c), x, y
				 * + charAscent); }
				 */
				if (underscore && !isHidden) {
					// g2d.drawLine(x, y + charAscent + 2, x + charWidth, y + charAscent + 2);

					// FIX: Draw line at the absolute bottom of the cell (height - 1).
					// Previous logic (charAscent + 2) pushed the line into the next row,
					// causing it to be overwritten by the next row's background fill.
					// int lineY = y + charHeight - 1;
					// g2d.drawLine(x, lineY, x + charWidth, lineY);
					// FIX 3: USE FILLRECT FOR UNDERSCORE
					// drawLine can be inconsistent with sub-pixel scaling.
					// fillRect guarantees a 1px (or scaled equivalent) line.
					// Anchored at the very bottom of the cell.

					// At some point, we may decide NOT to underscore NULL characters
					// which means saving the raw character so that we can test it here:
					// FIX: Don't underline Nulls, even if they render as spaces.
					// Only underline if it's a real character or a real space (0x40).
					// if (rawChar != '\0' && !screenModel.isFieldStart(pos)) {
					g2d.fillRect(x, y + charHeight - 1, charWidth, 1);
				}
			}
		}

		// 5. DRAW CURSOR & CROSSHAIR
		if (!screenModel.isKeyboardLocked() && hasFocus()) {
			int cPos = screenModel.getCursorPos();
			if (cPos >= 0 && cPos < buffer.length) {
				int cRow = cPos / cols;
				int cCol = cPos % cols;
				int cx = marginLeft + (cCol * charWidth);
				int cy = marginTop + (cRow * charHeight);

				// --- NEW: CROSSHAIR LOGIC ---
				if (showCrosshair) {
					Color cc = screenModel.getCursorColor();
					// Create an "Ultra-Light" version (15% Opacity)
					g2d.setColor(new Color(cc.getRed(), cc.getGreen(), cc.getBlue(), 40));

					// Calculate center of the character cell
					int midX = cx + (charWidth / 2);
					int midY = cy + (charHeight / 2);

					// Draw Horizontal Line (Full Width)
					g2d.drawLine(0, midY, getWidth(), midY); // Note: getWidth() works because we are in scaled context

					// Draw Vertical Line (Full Height)
					g2d.drawLine(midX, 0, midX, getHeight());
				}
				// -----------------------------

				// --- CURSOR DRAWING LOGIC ---
				// START CHANGE: Only draw if Blink is DISABLED or we are in the VISIBLE phase
				if (!cursorBlinkEnabled || blinkState) {
					g2d.setColor(screenModel.getCursorColor());

					if (cursorStyle == CursorStyle.BLOCK) {
						g2d.setXORMode(getBackground());
						g2d.fillRect(cx, cy, charWidth, charHeight);
						g2d.setPaintMode();
					} else if (cursorStyle == CursorStyle.UNDERSCORE) {
						g2d.fillRect(cx, cy + charHeight - 2, charWidth, 2);
					} else {
						g2d.fillRect(cx, cy, 2, charHeight);
					}
				}
			}
		}

		g2d.setTransform(oldTransform);
	}

	// --- MOUSE COORDINATE MAPPING ---
	// "New" version uses LayoutMetrics (still broken)
	private int screenPositionFromMouseNew(int x, int y) {
		if (screenModel == null || charWidth <= 0 || charHeight <= 0)
			return -1;
		int cols = screenModel.getCols();
		int rows = screenModel.getRows();

		LayoutMetrics layout = computeLayout(getWidth(), getHeight());
		double logicalX = (x - layout.marginLeft()) / layout.scaleX();
		double logicalY = (y - layout.marginTop()) / layout.scaleY();

		if (logicalX < 0 || logicalY < 0)
			return -1;

		int col = (int) (logicalX / charWidth);
		int row = (int) (logicalY / charHeight);

		if (col >= 0 && col < cols && row >= 0 && row < rows) {
			return row * cols + col;
		}
		return -1;
	}

	private int screenPositionFromMouse(int x, int y) {
		if (screenModel == null)
			return -1;
		int cols = screenModel.getCols();
		int rows = screenModel.getRows();
		int gridWidth = cols * charWidth;
		int gridHeight = rows * charHeight;
		if (gridWidth == 0 || gridHeight == 0)
			return -1;

		int w = getWidth();
		int h = getHeight();

		// Match paintComponent logic
		boolean closeEnoughWidth = Math.abs(w - gridWidth) < (charWidth * 2);
		boolean closeEnoughHeight = Math.abs(h - gridHeight) < (charHeight * 2);

		double scaleX = 1.0, scaleY = 1.0;
		int marginLeft = 0, marginTop = 0;

		if (closeEnoughWidth && closeEnoughHeight) {
			scaleX = (double) w / (double) gridWidth;
			scaleY = (double) h / (double) gridHeight;
		} else {
			if (w > gridWidth)
				marginLeft = (w - gridWidth) / 2;
			if (h > gridHeight)
				marginTop = (h - gridHeight) / 2;
		}

		// Un-map coordinates
		int logicalX = (int) ((x / scaleX) - marginLeft);
		int logicalY = (int) ((y / scaleY) - marginTop);

		int col = logicalX / charWidth;
		int row = logicalY / charHeight;

		if (col >= 0 && col < cols && row >= 0 && row < rows) {
			return row * cols + col;
		}
		return -1;
	}

	// THE MISSING METHOD
	private boolean isPosSelected(int pos) {
		if (selectionStart < 0 || selectionEnd < 0)
			return false;
		int s = Math.min(selectionStart, selectionEnd);
		int e = Math.max(selectionStart, selectionEnd);
		return pos >= s && pos <= e;
	}

	public void setCursorStyle(CursorStyle style) {
		this.cursorStyle = style;
		repaint();
	}

	public Font getTerminalFont() {
		return terminalFont;
	}

	public void clearSelection() {
		selectionStart = -1;
		selectionEnd = -1;
		repaint();
	}

	public void selectAll() {
		selectionStart = 0;
		selectionEnd = screenModel.getSize() - 1;
		repaint();
	}

	public String getSelectedText() {
		if (selectionStart < 0 || selectionEnd < 0)
			return "";
		int s = Math.min(selectionStart, selectionEnd);
		int e = Math.max(selectionStart, selectionEnd);
		StringBuilder sb = new StringBuilder();
		int cols = screenModel.getCols();
		for (int i = s; i <= e; i++) {
			char c = screenModel.getChar(i);
			switch (c) {
			case 0x00:
			case 0x0C:
			case 0x0D:
			case 0x15:
			case 0x19:
			case 0xFF:
				sb.append(' ');
				break;
			case '\uE000':
				sb.append('\u25CF');
				break;
			case '\uE001':
				sb.append('*');
				break;
			case '\uE002':
				sb.append(';');
				break;
			case '\uE003':
			case '\uE004':
			case '\uE005':
			case '\uE006':
			case '\uE007':
				sb.append(' ');
				break;
			default:
				sb.append(c);
				break;
			}
			if ((i + 1) % cols == 0)
				sb.append('\n');
		}
		return sb.toString().trim();
	}

	public boolean hasSelection() {
		return selectionStart >= 0 && selectionEnd >= 0;
	}
}
