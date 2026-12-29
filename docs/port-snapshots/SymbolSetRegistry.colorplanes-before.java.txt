package com.tn3270.model;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores per-code-point glyph bitmaps for Loadable Symbol Sets (LSS).
 *
 * <p>When a host sends a Load Programmed Symbols (Load PS) structured field
 * (SFID 0x06, GA23-0059 chapter 5), the bitmap rows for each code point are
 * decoded here into {@link BufferedImage}s of type {@code TYPE_INT_ARGB}.
 * Each image uses the alpha channel as a 1-bit mask:
 * <ul>
 *   <li>Fully opaque ({@code alpha = 0xFF}) where the glyph bit is 1</li>
 *   <li>Fully transparent ({@code alpha = 0x00}) where the glyph bit is 0</li>
 * </ul>
 * The foreground colour is applied by the renderer at paint time, so the
 * images stored here are colour-neutral — they carry shape only.</p>
 *
 * <p>Thread safety: instances are mutated only on the EDT (via the data-stream
 * reader posting to {@code SwingUtilities.invokeLater}) and read only during
 * {@code paintComponent}.  No additional synchronisation is required.</p>
 */
public class SymbolSetRegistry {

    /**
     * Outer key: set ID byte (unsigned, stored as int to avoid sign issues).
     * Inner array: 256 slots, one per EBCDIC code point; null = not loaded.
     */
    private final Map<Integer, BufferedImage[]> sets = new HashMap<>();

    // ------------------------------------------------------------------
    // Write path — called by the LPS structured-field handler
    // ------------------------------------------------------------------

    /**
     * Decodes a single glyph's packed bit rows and stores the result.
     *
     * @param setId     the set ID byte from the LPS header (signed Java byte;
     *                  widened to unsigned int internally via {@code & 0xFF})
     * @param codePoint the EBCDIC code point being loaded (0–255)
     * @param sdw       symbol width in pels (bits per row)
     * @param sdh       symbol height in pels (number of rows)
     * @param rows      packed bit data: {@code ceil(sdw/8) * sdh} bytes,
     *                  MSB first within each byte, rows top to bottom
     */
    public void load(byte setId, int codePoint, int sdw, int sdh, byte[] rows) {
        if (codePoint < 0 || codePoint > 255 || sdw <= 0 || sdh <= 0)
            return;

        int key = setId & 0xFF;
        BufferedImage[] glyphs = sets.computeIfAbsent(key, k -> new BufferedImage[256]);

        BufferedImage img = new BufferedImage(sdw, sdh, BufferedImage.TYPE_INT_ARGB);
        int rowBytes = (sdw + 7) / 8;

        for (int row = 0; row < sdh; row++) {
            for (int col = 0; col < sdw; col++) {
                int byteIndex = row * rowBytes + (col / 8);
                int bitIndex  = 7 - (col % 8);                 // MSB first

                if (byteIndex < rows.length) {
                    boolean bit = ((rows[byteIndex] >> bitIndex) & 1) == 1;
                    // Opaque white where the bit is set; transparent elsewhere.
                    // The renderer will colorise using AlphaComposite at paint time.
                    img.setRGB(col, row, bit ? 0xFFFFFFFF : 0x00000000);
                }
            }
        }

        glyphs[codePoint] = img;
    }

    /**
     * Stores one Load PS type 1 glyph record: a 2-byte vertical slice
     * (pixel column 0, bit 15 = top row) followed by row bytes (pixel
     * columns 1-8). The glyph is 9 pels wide.
     *
     * @param height rows to keep (the device cell height, at most 16)
     * @param record the 18-byte type 1 record
     */
    public void loadType1(byte setId, int codePoint, int height, byte[] record) {
        int h = Math.min(height, 16);
        byte[] packed = new byte[2 * h];
        for (int r = 0; r < h; r++) {
            int bits = GddmFrameBuffer.rowBits(record, r) << 7; // 9 bits, MSB first, in 16
            packed[2 * r]     = (byte) (bits >> 8);
            packed[2 * r + 1] = (byte) bits;
        }
        load(setId, codePoint, GddmFrameBuffer.GLYPH_W, h, packed);
    }

    public void dumpLoadedSets() {
    for (Map.Entry<Integer, BufferedImage[]> entry : sets.entrySet()) {
        int setId = entry.getKey();
        BufferedImage[] glyphs = entry.getValue();

        int count = 0;
        for (BufferedImage glyph : glyphs) {
            if (glyph != null) {
                count++;
            }
        }

        //System.out.printf("LSS set %02X: %d glyphs loaded%n",
        //        setId, count);
    }
}

    /**
     * Removes all loaded glyphs for a single set.
     * Called when the Load PS CLEAR flag is set.
     *
     * @param setId the set ID to clear (signed Java byte; widened internally)
     */
    public void clearSet(byte setId) {
        sets.remove(setId & 0xFF);
    }

    /**
     * Removes all loaded glyphs for every set.
     * Called on Erase Write / screen clear.
     */
    public void clearAll() {
        sets.clear();
    }

    // ------------------------------------------------------------------
    // Read path — called by TerminalPanel.paintComponent
    // ------------------------------------------------------------------

    /**
     * Returns the glyph image for the given set ID and code point,
     * or {@code null} if that code point has not been loaded.
     *
     * @param setId     the set ID byte from the per-cell charset array
     *                  (signed Java byte; widened internally)
     * @param codePoint the EBCDIC code point (0–255)
     * @return the glyph {@link BufferedImage}, or {@code null}
     */
    public BufferedImage glyph(byte setId, int codePoint) {
        BufferedImage[] glyphs = sets.get(setId & 0xFF);
        if (glyphs == null || codePoint < 0 || codePoint > 255)
            return null;
        return glyphs[codePoint];
    }

    /**
     * Returns {@code true} if any glyphs have been loaded for the given set ID.
     *
     * @param setId the set ID to test (signed Java byte; widened internally)
     */
    public boolean hasSet(byte setId) {
        BufferedImage[] glyphs = sets.get(setId & 0xFF);
        if (glyphs == null)
            return false;
        for (BufferedImage g : glyphs)
            if (g != null) return true;
        return false;
    }

    /**
     * Returns the number of set IDs that have at least one loaded glyph.
     * Useful for diagnostics and the Debug menu.
     */
    public int loadedSetCount() {
        int count = 0;
        for (Map.Entry<Integer, BufferedImage[]> e : sets.entrySet()) {
            for (BufferedImage g : e.getValue())
                if (g != null) { count++; break; }
        }
        return count;
    }
}
