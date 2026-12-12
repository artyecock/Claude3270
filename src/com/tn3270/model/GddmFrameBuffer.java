package com.tn3270.model;

import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.util.HashMap;
import java.util.Map;

/**
 * Glyph store and renderer for GDDM SFID 0x06 raster tile content.
 *
 * <h3>SFID 0x06 tile format (reverse-engineered from live z/VM streams)</h3>
 * <pre>
 * Offset  Size  Meaning
 *   0      1    0xA1 — tile marker  (0x21 = init descriptor, ignored)
 *   1      1    Set ID (e.g. 0xE4)
 *   2      1    xOff — the byte itself IS the starting EBCDIC character code for the first glyph
 *   3      1    0x04 — tile subtype
 *   4      1    0x06 — tile type
 *   5–8    4    0x00000000 — reserved
 *   9      1    rowBand — dither layer: 0x01=finest(bright), 0x02=medium, 0x04=coarsest(dim)
 *  10..N   —    Glyph records: GLYPH_H bytes pixel data + 4 bytes zero padding = GLYPH_H+4 bytes/char
 * </pre>
 *
 * <h3>How glyphs map to screen positions</h3>
 * <p>Each tile glyph record corresponds to a specific character code point.
 * The first glyph in a tile is for character code {@code startCode = xOff}.
 * Consecutive glyph records advance the code point by 1.</p>
 *
 * <p>At render time, the screen model is walked: for each cell with a GDDM charset
 * (SA CHARSET attribute ≠ 0), the cell's raw EBCDIC code point is looked up in this
 * store to retrieve its glyph bitmaps, which are combined to produce a coloured pixel.</p>
 *
 * <h3>Colour + intensity encoding</h3>
 * <p>The <em>set ID</em> determines the pixel colour: E4=Red, E5=Green, E7=Blue.
 * The <em>bands</em> within a set encode brightness via ordered dithering:
 * band 0x04 marks the coarsest (darkest) pixels, band 0x02 adds medium-bright pixels,
 * band 0x01 adds the finest (brightest) pixels.  Since band4 ⊇ band2 ⊇ band1
 * approximately, the number of bands lit at a pixel encodes its intensity level (0–3).</p>
 */
public class GddmFrameBuffer {

    /** Glyph width in pixels (8-bit rows, 1 byte per row). */
    public static final int GLYPH_W = 8;
    /**
     * Glyph height in rows as advertised to the host via SDH in Query Reply (Character Sets).
     * Must match the SDH value in TN3270Session — host sends exactly this many pixel rows per glyph.
     * The ADMSAVE capture was recorded with SDH=14; a live session with SDH=15 (IBM 3279 authentic)
     * would send 15-row glyphs and require GLYPH_H=15 here.
     */
    public static final int GLYPH_H = 14;
    /** Bytes per glyph record in the tile stream (GLYPH_H data bytes + 4 zero padding bytes). */
    private static final int RECORD_BYTES = GLYPH_H + 4;

    /**
     * 3270 extended colour code → RGB.  Covers F0–F7 (the 8 standard 3270 colours).
     * Index = colourCode & 0x0F (so F0→0, F1→1, … F7→7).
     * Index 0 (F0 = default) is treated as green (the default terminal phosphor colour).
     */
    private static final int[] COLOR_TABLE = {
        0x00AA00, // F0 — default green
        0x0055FF, // F1 — blue
        0xFF5555, // F2 — red
        0xFF55FF, // F3 — pink / magenta
        0x55FF55, // F4 — green
        0x55FFFF, // F5 — turquoise / cyan
        0xFFFF55, // F6 — yellow
        0xFFFFFF, // F7 — white
    };

    /**
     * Glyph store: key = (setId &lt;&lt; 8) | codePoint, value = array of 3 band bitmaps
     * (index 0=band1, 1=band2, 2=band4), each a GLYPH_H-byte row array.
     * A null entry for a band slot means that band was not received.
     */
    private final Map<Integer, byte[][]> glyphs = new HashMap<>();

    /** True if at least one glyph has been stored. */
    private boolean hasContent = false;

    /** Erase all stored glyphs (called on SFID 0x03 Erase/Reset or Erase Write). */
    public void clear() {
        glyphs.clear();
        hasContent = false;
    }

    /**
     * Decode one SFID 0x06 tile payload (bytes starting at the marker byte 0xA1 or 0x21)
     * and store the glyph bitmaps indexed by (setId, codePoint, band).
     *
     * @param payload raw payload bytes starting at the marker byte
     * @param len     number of valid bytes in {@code payload}
     */
    public void applyTile(byte[] payload, int len) {
        if (len < 1) return;
        int marker = payload[0] & 0xFF;

        // 0x21 = small initialisation descriptor — no glyph data, ignore safely.
        if (marker == 0x21) return;
        if (marker != 0xA1) return;
        if (len < 10 + RECORD_BYTES) return;

        // Header fields:
        int setId   = payload[1] & 0xFF;              // e.g. 0xE4
        int xOff    = payload[2] & 0xFF;              // starting EBCDIC character code
        int rawBand = payload[9] & 0xFF;              // 0x01, 0x02, or 0x04

        // Map raw band byte to slot index 0/1/2
        int bandSlot;
        if      (rawBand == 0x01) bandSlot = 0;
        else if (rawBand == 0x02) bandSlot = 1;
        else if (rawBand == 0x04) bandSlot = 2;
        else return; // unknown band — ignore

        int dataOff = 10; // glyph records start here
        int code    = xOff;


        while (dataOff + RECORD_BYTES <= len) {
            // 14 bytes pixel data at offset 0, 4 bytes zero padding — no header byte.
            byte[] rows = new byte[GLYPH_H];
            System.arraycopy(payload, dataOff, rows, 0, GLYPH_H);

            int key = (setId << 8) | (code & 0xFF);
            byte[][] bands = glyphs.get(key);
            if (bands == null) {
                bands = new byte[3][];
                glyphs.put(key, bands);
            }
            bands[bandSlot] = rows;

            hasContent = true;
            code++;
            dataOff += RECORD_BYTES;
        }
    }

    /** True if any glyph has been stored. */
    public boolean hasContent() {
        return hasContent;
    }

    /**
     * Renders GDDM raster tiles into a {@code cols*charW × rows*charH} image.
     * <p>
     * The 3 dither bands encode independent RGB colour planes:
     * rowBand 0x01 → Blue, 0x02 → Red, 0x04 → Green.
     * Each band's bits are painted additively — a pixel lit in 0x01+0x02 produces Magenta, etc.
     */
    public BufferedImage render(int screenRows, int screenCols,
                                byte[] charsets, byte[] rawCodes, byte[] extColors,
                                int charW, int charH) {
        int imgW = screenCols * charW;
        int imgH = screenRows * charH;
        BufferedImage img = new BufferedImage(imgW, imgH, BufferedImage.TYPE_INT_ARGB);
        WritableRaster raster = img.getRaster();

        // Render cell by cell with per-band RGB channels.
        // IBM GDDM color raster encoding:
        //   band slot 0 (rowBand=0x01) → Blue  channel
        //   band slot 1 (rowBand=0x02) → Red   channel
        //   band slot 2 (rowBand=0x04) → Green channel
        // Each lit pixel contributes its channel additively.
        int[] tmp = new int[4];
        int bufLen = screenRows * screenCols;
        for (int pos = 0; pos < bufLen; pos++) {
            int cs = charsets[pos] & 0xFF;
            if (cs == 0) continue;
            int code = (rawCodes != null) ? (rawCodes[pos] & 0xFF) : -1;
            if (code < 0) continue;
            byte[][] bands = glyphs.get((cs << 8) | (code & 0xFF));
            if (bands == null) continue;

            int sc    = pos % screenCols;
            int sr    = pos / screenCols;
            int cellX = sc * charW;
            int cellY = sr * charH;

            for (int dy = 0; dy < charH; dy++) {
                int gr = dy * GLYPH_H / charH;
                int b0 = (bands[0] != null) ? (bands[0][gr] & 0xFF) : 0;
                int b1 = (bands[1] != null) ? (bands[1][gr] & 0xFF) : 0;
                int b2 = (bands[2] != null) ? (bands[2][gr] & 0xFF) : 0;
                if ((b0 | b1 | b2) == 0) continue;
                int py = cellY + dy;
                for (int dx = 0; dx < charW; dx++) {
                    int mask = 0x80 >> (dx * GLYPH_W / charW);
                    int r  = (b1 & mask) != 0 ? 0xFF : 0;
                    int g  = (b2 & mask) != 0 ? 0xFF : 0;
                    int bl = (b0 & mask) != 0 ? 0xFF : 0;
                    if ((r | g | bl) == 0) continue;
                    // Additive blend with any existing pixel (from another set)
                    raster.getPixel(cellX + dx, py, tmp);
                    tmp[0] = Math.min(255, tmp[0] + r);
                    tmp[1] = Math.min(255, tmp[1] + g);
                    tmp[2] = Math.min(255, tmp[2] + bl);
                    tmp[3] = 255;
                    raster.setPixel(cellX + dx, py, tmp);
                }
            }
        }

        // Gap fill: scan each pixel column for runs of transparent pixels (alpha=0)
        // that are bounded above AND below by opaque pixels, within the same cell row band.
        // Restricting fills to within charH-pixel bands prevents smearing across cell boundaries,
        // which would otherwise blend the bottom of one glyph row into the top of the next.
        int[] top = new int[4], bot = new int[4], pix = new int[4];
        for (int px = 0; px < imgW; px++) {
            for (int cellRow = 0; cellRow < screenRows; cellRow++) {
                int bandStart = cellRow * charH;
                int bandEnd   = bandStart + charH;   // exclusive — one past last pixel of band
                int py = bandStart + 1;
                while (py < bandEnd - 1) {
                    raster.getPixel(px, py, pix);
                    if (pix[3] != 0) { py++; continue; }           // lit pixel — skip
                    // Found start of a transparent run; find its end (within this band)
                    int runStart = py;
                    while (py < bandEnd - 1 && pix[3] == 0) {
                        py++;
                        raster.getPixel(px, py, pix);
                    }
                    int runEnd = py - 1;                            // last transparent row
                    // Check bounds: need a lit pixel above runStart and at py (runEnd+1)
                    raster.getPixel(px, runStart - 1, top);
                    if (top[3] == 0 || pix[3] == 0) continue;     // not bounded — leave dark
                    // bot is pix (the first lit pixel after the run)
                    System.arraycopy(pix, 0, bot, 0, 4);
                    int runLen = runEnd - runStart + 1;
                    // Linear interpolation across the run
                    for (int i = 0; i < runLen; i++) {
                        float t = (float)(i + 1) / (runLen + 1);   // 0..1 exclusive
                        int[] out = {
                            Math.round(top[0] * (1-t) + bot[0] * t),
                            Math.round(top[1] * (1-t) + bot[1] * t),
                            Math.round(top[2] * (1-t) + bot[2] * t),
                            255
                        };
                        raster.setPixel(px, runStart + i, out);
                    }
                }
            }
        }
        return img;
    }
}
