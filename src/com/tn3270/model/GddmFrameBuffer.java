package com.tn3270.model;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Glyph store and renderer for GDDM SFID 0x06 raster tile content.
 */
public class GddmFrameBuffer {

    /** Glyph width in pixels (8-bit rows, 1 byte per row). */
    public static final int GLYPH_W = 8;

    /** Default glyph height for legacy captures (e.g., SDH=14). */
    public static final int DEFAULT_GLYPH_H = 14;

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

    public GddmFrameBuffer(int glyphHeight) {
        this(glyphHeight, DEFAULT_RECORD_PAD);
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
        this.recordBytes = glyphHeight + recordPad;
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
            byte[] rows = new byte[glyphHeight];
            System.arraycopy(payload, dataOff, rows, 0, glyphHeight);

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
                    int b0 = (bands[0] != null && gr < bands[0].length) ? (bands[0][gr] & 0xFF) : 0;
                    int b1 = (bands[1] != null && gr < bands[1].length) ? (bands[1][gr] & 0xFF) : 0;
                    int b2 = (bands[2] != null && gr < bands[2].length) ? (bands[2][gr] & 0xFF) : 0;
                    if ((b0 | b1 | b2) == 0) continue;

                    int py = cellY + gr;
                    if (py >= imgH) break;

                    for (int gx = 0; gx < GLYPH_W; gx++) {
                        int px = cellX + gx;
                        if (px >= imgW) break;

                        int mask = 0x80 >> gx;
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