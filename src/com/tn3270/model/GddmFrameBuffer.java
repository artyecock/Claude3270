package com.tn3270.model;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Glyph store and renderer for GDDM SFID 0x06 raster tile content.
 *
 * <p>Glyph records are the 3270 "Load PS" type 1 (18-byte) form: a 2-byte
 * 16-bit vertical slice followed by 8-bit horizontal row slices. The vertical
 * slice is pixel column 0 of the 9-wide cell (bit 15 = top row); the row bytes
 * are pixel columns 1-8. For a 9x12 cell the last 4 bytes are zero.
 */
public class GddmFrameBuffer {

    /** Glyph width in pixels: 1 column from the vertical slice + 8 from the row bytes. */
    public static final int GLYPH_W = 9;

    /** Bytes of vertical slice at the start of each glyph record. */
    private static final int SLICE_BYTES = 2;

    /** Default glyph height (9x12 cell). */
    public static final int DEFAULT_GLYPH_H = 12;

    /** Default trailing zero-padding bytes per glyph record in SFID 0x06 tiles. */
    public static final int DEFAULT_RECORD_PAD = 4;

    private final int glyphHeight;
    private final int recordPad;
    private final int recordBytes;

    /**
     * Glyph store: key = (setId << 8) | codePoint, value = array of 3 band bitmaps
     * (index 0=band1/0x01, 1=band2/0x02, 2=band4/0x04), each a glyphHeight-byte array.
     */
    private final Map<Integer, byte[][]> glyphs = new HashMap<>();

    /** Tracks seen set IDs for quick band-completeness checks. */
    private final Set<Integer> seenSetIds = new HashSet<>();

    /** True if at least one glyph has been stored. */
    private boolean hasContent = false;

    /** Optional diagnostic logging for stride/band mismatches. */
    private boolean debugLogging = false;
    private int misalignedTileCount = 0;

    public GddmFrameBuffer() {
        this(DEFAULT_GLYPH_H, DEFAULT_RECORD_PAD);
    }

    /** Type 1 records are always 18 bytes: 2-byte slice + 16 row bytes, zero-padded below the cell height. */
    public GddmFrameBuffer(int glyphHeight) {
        this(glyphHeight, Math.max(0, 16 - glyphHeight));
    }

    public GddmFrameBuffer(int glyphHeight, int recordPad) {
        if (glyphHeight <= 0) {
            throw new IllegalArgumentException("glyphHeight must be > 0");
        }
        if (recordPad < 0) {
            throw new IllegalArgumentException("recordPad must be >= 0");
        }
        this.glyphHeight = glyphHeight;
        this.recordPad = recordPad;
        this.recordBytes = SLICE_BYTES + glyphHeight + recordPad;
    }

    public int getGlyphHeight() {
        return glyphHeight;
    }

    public int getRecordBytes() {
        return recordBytes;
    }

    public void setDebugLogging(boolean enabled) {
        this.debugLogging = enabled;
    }

    /** Erase all stored glyphs (called on SFID 0x03 Erase/Reset or Erase Write). */
    public void clear() {
        glyphs.clear();
        seenSetIds.clear();
        hasContent = false;
        misalignedTileCount = 0;
    }

    /**
     * Decode one SFID 0x06 tile payload (bytes starting at 0xA1 or 0x21)
     * and store the glyph bitmaps indexed by (setId, codePoint, band).
     */
    public void applyTile(byte[] payload, int len) {
        if (payload == null || len < 1) return;
        int marker = payload[0] & 0xFF;

        // 0x21 = small initialisation descriptor — no glyph data, ignore safely.
        if (marker == 0x21) return;
        if (marker != 0xA1) return;
        if (len < 10 + recordBytes) return;

        int setId   = payload[1] & 0xFF;
        int xOff    = payload[2] & 0xFF;
        int rawBand = payload[9] & 0xFF;

        int bandSlot;
        if      (rawBand == 0x01) bandSlot = 0;
        else if (rawBand == 0x02) bandSlot = 1;
        else if (rawBand == 0x04) bandSlot = 2;
        else return;

        int payloadBodyLen = len - 10;
        int remainder = payloadBodyLen % recordBytes;
        if (remainder != 0 && debugLogging && misalignedTileCount < 16) {
            misalignedTileCount++;
            System.err.printf(
                "GddmFrameBuffer: tile set=0x%02X band=0x%02X len=%d body=%d not multiple of stride=%d (rem=%d)%n",
                setId, rawBand, len, payloadBodyLen, recordBytes, remainder
            );
        }

        int dataOff = 10;
        int code    = xOff;

        while (dataOff + recordBytes <= len) {
            byte[] rows = new byte[SLICE_BYTES + glyphHeight];
            System.arraycopy(payload, dataOff, rows, 0, rows.length);

            int key = (setId << 8) | (code & 0xFF);
            byte[][] bands = glyphs.computeIfAbsent(key, k -> new byte[3][]);
            bands[bandSlot] = rows;
            seenSetIds.add(setId);

            hasContent = true;
            code = (code + 1) & 0xFF;
            dataOff += recordBytes;
        }
    }

    /** True if any glyph has been stored. */
    public boolean hasContent() {
        return hasContent;
    }

    /**
     * Returns the 9-bit pixel row for glyph row {@code gr}: bit 8 (leftmost
     * pixel) comes from the vertical slice, bits 7-0 from the row byte.
     */
    public static int rowBits(byte[] glyph, int gr) {
        if (glyph == null || SLICE_BYTES + gr >= glyph.length) return 0;
        int slice = ((glyph[0] & 0xFF) << 8) | (glyph[1] & 0xFF);
        int left = (gr < 16) ? (slice >> (15 - gr)) & 1 : 0;
        return (left << 8) | (glyph[SLICE_BYTES + gr] & 0xFF);
    }

    /**
     * Returns true if the given charset byte is a GDDM graphic set that this
     * frame buffer can render.
     */
    public static boolean isGddmCharset(int cs) {
        return cs == 0xE4 || cs == 0xE5 || cs == 0xE7;
    }

    /**
     * Renders GDDM raster tiles at native glyph resolution:
     * {@code cols*GLYPH_W × rows*glyphHeight} ARGB pixels.
     */
    public BufferedImage render(int screenRows, int screenCols,
                                byte[] charsets, byte[] rawCodes, byte[] extColors) {
        int imgW = Math.max(1, screenCols * GLYPH_W);
        int imgH = Math.max(1, screenRows * glyphHeight);
        int[] argb = new int[imgW * imgH];

        if (charsets != null && hasContent) {
            int bufLen = Math.min(screenRows * screenCols, charsets.length);
            for (int pos = 0; pos < bufLen; pos++) {
                int cs = charsets[pos] & 0xFF;
                if (!isGddmCharset(cs)) continue;

                int code = (rawCodes != null && pos < rawCodes.length) ? (rawCodes[pos] & 0xFF) : -1;
                if (code < 0) continue;

                byte[][] bands = glyphs.get((cs << 8) | code);
                if (bands == null) continue;

                int sc    = pos % screenCols;
                int sr    = pos / screenCols;
                int cellX = sc * GLYPH_W;
                int cellY = sr * glyphHeight;

                for (int gr = 0; gr < glyphHeight; gr++) {
                    int b0 = rowBits(bands[0], gr);
                    int b1 = rowBits(bands[1], gr);
                    int b2 = rowBits(bands[2], gr);
                    if ((b0 | b1 | b2) == 0) continue;

                    int py = cellY + gr;
                    if (py >= imgH) break;

                    for (int gx = 0; gx < GLYPH_W; gx++) {
                        int px = cellX + gx;
                        if (px >= imgW) break;

                        int mask = 0x100 >> gx;
                        int r  = (b1 & mask) != 0 ? 0xFF : 0;
                        int g  = (b2 & mask) != 0 ? 0xFF : 0;
                        int bl = (b0 & mask) != 0 ? 0xFF : 0;
                        if ((r | g | bl) == 0) continue;

                        int idx = py * imgW + px;
                        int existing = argb[idx];
                        int er = (existing >>> 16) & 0xFF;
                        int eg = (existing >>> 8) & 0xFF;
                        int eb = existing & 0xFF;

                        int nr = Math.min(255, er + r);
                        int ng = Math.min(255, eg + g);
                        int nb = Math.min(255, eb + bl);
                        argb[idx] = (0xFF << 24) | (nr << 16) | (ng << 8) | nb;
                    }
                }
            }
        }

        BufferedImage img = new BufferedImage(imgW, imgH, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, imgW, imgH, argb, 0, imgW);
        return img;
    }
}