package com.tn3270.model;

import java.awt.Color;
import java.awt.Dimension;
import java.util.Arrays;
import java.util.Map;

public class ScreenModel {
	private String modelName;
	private int rows;
	private int cols;
	private int primaryRows;
	private int primaryCols;
	private int alternateRows;
	private int alternateCols;
	private boolean useAlternateSize = true;

	private char[] buffer;
	private byte[] rawCodes;  // Pre-translation EBCDIC byte, used by LSS glyph lookup
	private byte[] attributes;
	private boolean[] fieldStarts;
	private byte[] extendedColors;
	private byte[] highlighting;
	private byte[] charsets; // Stores Character Set ID (e.g. 0xF1 for APL)

	private int cursorPos = 0;

	// Defaults for standard 3270 colors
	private Color[] palette = { Color.BLACK, Color.BLUE, Color.RED, Color.MAGENTA, Color.GREEN, Color.CYAN,
			Color.YELLOW, Color.WHITE };

	private Color screenBackground = Color.BLACK;
	private Color defaultForeground = Color.GREEN;
	private Color cursorColor = Color.WHITE;

	private boolean keyboardLocked = false;
	private boolean insertMode = false;

	// Temp holders for current processing context
	private byte currentColor = 0;
	private byte currentHighlight = 0;
	private byte currentCharset = 0;

	public ScreenModel(String modelName, Map<String, Dimension> models) {
		this.modelName = modelName;
		Dimension dim = models.get(modelName);
		if (dim == null)
			dim = new Dimension(80, 24);

		// For models whose alternate size equals their only real size (3290/DYNAMIC),
		// set primary == alternate so that an Erase Write (which switches to primary)
		// never shrinks the screen back to the default 24x80.
		// For all other models the primary is the standard 24x80 partition.
		if (dim.width != 80 || dim.height != 24) {
			this.primaryCols = dim.width;
			this.primaryRows = dim.height;
		} else {
			this.primaryCols = 80;
			this.primaryRows = 24;
		}
		this.alternateCols = dim.width;
		this.alternateRows = dim.height;

		this.rows = alternateRows;
		this.cols = alternateCols;

		int size = Math.max(4000, rows * cols);
		buffer = new char[size];
		rawCodes = new byte[size];
		attributes = new byte[size];
		fieldStarts = new boolean[size];
		extendedColors = new byte[size];
		highlighting = new byte[size];
		charsets = new byte[size];

		clearScreen();
	}

	public void clearScreen() {
		Arrays.fill(buffer, '\0');
		Arrays.fill(rawCodes, (byte) 0);
		Arrays.fill(attributes, (byte) 0);
		Arrays.fill(fieldStarts, false);
		Arrays.fill(extendedColors, (byte) 0);
		Arrays.fill(highlighting, (byte) 0);
		Arrays.fill(charsets, (byte) 0);
		cursorPos = 0;
	}

	public void resetMDT() {
		for (int i = 0; i < attributes.length; i++)
			attributes[i] &= ~0x01;
	}

	// --- Data Accessors ---
	public int getSize() {
		// Return the Logical Screen Size (Rows * Cols)
		// NOT the physical buffer size (which is padded to 4000)
		return rows * cols;
	}

	public char getChar(int i) {
		return (i >= 0 && i < buffer.length) ? buffer[i] : '\0';
	}

	public void setChar(int i, char c) {
		if (i >= 0 && i < buffer.length)
			buffer[i] = c;
	}

	/**
	 * Stores the pre-translation EBCDIC byte alongside the translated character.
	 * Required by the LSS renderer to look up loaded glyphs by code point.
	 */
	public void setRawCode(int i, byte rawEbcdic) {
		if (i >= 0 && i < rawCodes.length)
			rawCodes[i] = rawEbcdic;
	}

	public byte[] getRawCodes() {
		return rawCodes;
	}

	public byte getAttr(int i) {
		return (i >= 0 && i < attributes.length) ? attributes[i] : 0;
	}

	public void setAttr(int i, byte b) {
		if (i >= 0 && i < attributes.length)
			attributes[i] = b;
	}

	public void setExtendedColor(int i, byte b) {
		if (i >= 0 && i < extendedColors.length)
			extendedColors[i] = b;
	}

	public byte getExtendedColor(int i) {
		return (i >= 0 && i < extendedColors.length) ? extendedColors[i] : 0;
	}

	public void setHighlight(int i, byte b) {
		if (i >= 0 && i < highlighting.length)
			highlighting[i] = b;
	}

	public void setCharset(int i, byte b) {
		if (i >= 0 && i < charsets.length)
			charsets[i] = b;
	}

	public byte getCharset(int i) {
		return (i >= 0 && i < charsets.length) ? charsets[i] : 0;
	}

	public char[] getBuffer() {
		return buffer;
	}

	public byte[] getAttributes() {
		return attributes;
	}

	public byte[] getExtendedColors() {
		return extendedColors;
	}

	public byte[] getHighlight() {
		return highlighting;
	}

	public byte[] getCharsets() {
		return charsets;
	}

	// --- State Accessors ---
	public int getRows() {
		return rows;
	}

	public int getCols() {
		return cols;
	}

	public int getAlternateRows() {
		return alternateRows;
	}

	public int getAlternateCols() {
		return alternateCols;
	}

	public int getCursorPos() {
		return cursorPos;
	}

	public void setCursorPos(int p) {
		this.cursorPos = p;
	}

	public boolean isAlternateSize() {
		return useAlternateSize;
	}

	public void setUseAlternateSize(boolean b) {
		this.useAlternateSize = b;
		if (b) {
			rows = alternateRows;
			cols = alternateCols;
		} else {
			rows = primaryRows;
			cols = primaryCols;
		}
	}

	// --- Palette & Colors ---
	public void setPalette(Color[] colors) {
		if (colors != null && colors.length >= 8) {
			this.palette = colors;
		}
	}

	public Color[] getPalette() {
		return palette;
	}

	public void setScreenBackground(Color c) {
		this.screenBackground = c;
	}

	public Color getScreenBackground() {
		return screenBackground;
	}

	public void setDefaultForeground(Color c) {
		this.defaultForeground = c;
	}

	public Color getDefaultForeground() {
		return defaultForeground;
	}

	public void setCursorColor(Color c) {
		this.cursorColor = c;
	}

	public Color getCursorColor() {
		return cursorColor;
	}

	// --- Field Logic Helpers ---
	// --- Field Logic Helpers ---

	public boolean isFieldStart(int pos) {
	    return pos >= 0
	            && pos < getSize()
	            && fieldStarts[pos];
	}

	public void setFieldStart(int pos, boolean value) {
	    if (pos >= 0 && pos < fieldStarts.length) {
	        fieldStarts[pos] = value;
	    }
	}

	public boolean isProtected(int pos) {
	    int start = findFieldStart(pos);

	    if (start == -1) {
	        return false;
	    }

	    return (attributes[start] & 0x20) != 0;
	}

	// FIX: Uses logical screen size (getSize()), NOT the physical buffer/array
	// length, to prevent reading into the oversized backing array.
	// Scans backward up to 'size' positions; (pos - i + size) % size handles
	// negative wrap correctly (Java's % can return negatives for negative inputs).
	// Returns -1 for unformatted screens (no field attributes found).
	public int findFieldStart(int pos) {
	    int size = getSize();

	    if (size <= 0 || pos < 0 || pos >= size) {
	        return -1;
	    }

	    for (int i = 0; i < size; i++) {
	        int p = (pos - i + size) % size;

	        if (fieldStarts[p]) {
	            return p;
	        }
	    }

	    return -1;
	}

	// FIX: Uses logical screen size (getSize()), NOT buffer.length, so the
	// forward scan stays within the presentation space.
	public int findNextField(int pos) {
	    int size = getSize();

	    if (size <= 0 || pos < 0 || pos >= size) {
	        return -1;
	    }

	    for (int i = 1; i <= size; i++) {
	        int p = (pos + i) % size;

	        if (fieldStarts[p]) {
	            return p;
	        }
	    }

	    return -1;
	}

	public void setModified(int pos) {
		int start = findFieldStart(pos);
		if (start != -1)
			attributes[start] |= 0x01;
	}

	public String getString(int start, int length) {
		if (start < 0 || length <= 0 || start >= buffer.length)
			return "";
		int end = Math.min(start + length, buffer.length);
		return new String(buffer, start, end - start);
	}

	public boolean isKeyboardLocked() {
		return keyboardLocked;
	}

	public void setKeyboardLocked(boolean b) {
		this.keyboardLocked = b;
	}

	// --- Context State (used by Protocol Parser) ---
	public void setCurrentColor(byte c) {
		this.currentColor = c;
	}

	public byte getCurrentColor() {
		return currentColor;
	}

	public void setCurrentHighlight(byte h) {
		this.currentHighlight = h;
	}

	public byte getCurrentHighlight() {
		return currentHighlight;
	}

	public void setCurrentCharset(byte c) {
		this.currentCharset = c;
	}

	public byte getCurrentCharset() {
		return currentCharset;
	}
}