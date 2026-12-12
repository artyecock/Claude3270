# GDDM Raster Image Rendering in Claude3270

## Overview

Claude3270 supports rendering full-colour raster images delivered by IBM GDDM (Graphical Data Display Manager)
over the TN3270 protocol. This document describes the wire format, the encoding model, and the implementation
choices made in `GddmFrameBuffer` and `TerminalPanel`.

---

## 1. The Wire Protocol (SFID 0x06)

GDDM delivers raster images using **Structured Field ID 0x06** ("Load PS Extended") embedded inside a
Write Structured Field (WSF, command 0xF3) stream. Each SFID 0x06 record delivers one tile of glyph bitmaps
for one colour band. A complete image requires 9 tiles (3 character sets × 3 bands).

### 1.1 Tile header (bytes 0–9 of payload)

| Offset | Size | Field     | Notes |
|--------|------|-----------|-------|
| 0      | 1    | Marker    | 0xA1 = data tile; 0x21 = init descriptor (ignored) |
| 1      | 1    | Set ID    | 0xE4, 0xE5, or 0xE7 — identifies which screen row band |
| 2      | 1    | xOff      | EBCDIC code point of the first glyph in this tile |
| 3      | 1    | Subtype   | Always 0x04 |
| 4      | 1    | Type      | Always 0x06 |
| 5–8    | 4    | Reserved  | Always 0x00000000 |
| 9      | 1    | rowBand   | Colour channel: 0x01=Blue, 0x02=Red, 0x04=Green |

### 1.2 Glyph records (bytes 10+ of payload)

Immediately after the 10-byte header, glyph records follow sequentially:

```
Record size: 18 bytes
  Bytes  0–13 : 14 pixel rows, 1 byte (8 bits) per row, MSB = leftmost pixel
  Bytes 14–17 : 4 zero padding bytes
```

The first record is for code point `xOff`, the second for `xOff+1`, etc.
Each byte encodes 8 horizontal pixels; bit 7 (0x80) is the leftmost pixel.

---

## 2. Screen Layout

GDDM uses three character sets that tile the screen in staggered horizontal bands:

| Set ID | Screen rows (approx.) | Colour |
|--------|----------------------|--------|
| 0xE4   | rows 5–11            | (see §3) |
| 0xE5   | rows 11–17           | (see §3) |
| 0xE7   | rows 17–23           | (see §3) |

Each GDDM cell on screen is identified by its **SA (Set Attribute) CHARSET** byte (0xE4/0xE5/0xE7)
stored in `ScreenModel.charsets[]` and its **raw EBCDIC code point** in `ScreenModel.rawCodes[]`.
The glyph lookup key is `(setId << 8) | codePoint`.

The host sets `SA COLOR = 0xF7` (white) uniformly for all GDDM cells — this is a monochrome-terminal
convention meaning "use terminal foreground". **Do not use `extColors` for GDDM pixel colour.** The
actual colour is encoded in the `rowBand` byte of each tile (see §3).

---

## 3. Colour Encoding

The three `rowBand` values map to RGB colour channels:

| rowBand | Band slot | Colour channel |
|---------|-----------|----------------|
| 0x01    | 0         | **Blue** |
| 0x02    | 1         | **Red** |
| 0x04    | 2         | **Green** |

This was determined empirically from a known test image (the IBM GDDM "mandrill" extended character set
demo). The bands are composited **additively** per pixel:
- Pixel lit in 0x02 only → Red (mandrill nose)
- Pixel lit in 0x01 only → Blue (mandrill cheek patches)
- Pixel lit in 0x04 only → Green (fur/background)
- Pixel lit in 0x01 + 0x02 → Magenta
- Pixel lit in 0x01 + 0x04 → Cyan
- Pixel lit in 0x02 + 0x04 → Yellow
- Pixel lit in 0x01 + 0x02 + 0x04 → White

Each tile band for a given (setId, codePoint) pair delivers a full 8×14-bit bitmap. All three band
bitmaps for the same (setId, codePoint) are stored in `bands[0..2]` and composited at render time.

---

## 4. Tile Delivery Sequence

A complete mandrill image uses exactly **9 tiles** per refresh:

```
[E4/01] [E4/02] [E4/04]   — Blue/Red/Green planes for set E4 (rows 5–11)
[E5/01] [E5/02] [E5/04]   — Blue/Red/Green planes for set E5 (rows 11–17)
[E7/01] [E7/02] [E7/04]   — Blue/Red/Green planes for set E7 (rows 17–23)
```

The tiles arrive **before** the SFID 0x40 Outbound3270DS that lays down the SA CHARSET data.
**Critical**: do NOT clear the glyph store on Erase Write — the host sends tiles first, then
issues an Erase Write (embedded in SFID 0x40) to position the charset markers. Clearing on
Erase Write would wipe all tiles before they can be rendered. Only clear on SFID 0x03 (Erase/Reset).

---

## 5. Rendering Pipeline

```
TN3270Session.processWSF()
  └─ SFID 0x06 → handleGddmRasterTile() → GddmFrameBuffer.applyTile()
  └─ SFID 0x40 → handleOutbound3270DS() → process3270Data()
       └─ Erase Write: clears screen model (NOT the glyph store)
       └─ SA CHARSET: sets charsets[pos] = 0xE4/E5/E7
       └─ Character data: sets rawCodes[pos] = glyph code point

TerminalPanel.paintComponent()
  Step 4a: For each cell with cs != 0 (GDDM cell):
           → skip drawString() to prevent text bleed-through
  Step 4b: GddmFrameBuffer.render() → produces cols*charW × rows*charH ARGB image
           → g2d.drawImage() with BILINEAR hint overlays it on the terminal
```

### 5.1 render() implementation

For each screen cell with `charsets[pos] != 0`:
1. Look up `bands[0..2]` by key `(cs << 8) | code`
2. For each destination pixel row `dy` in `[0, charH)`:
   - Map to source glyph row: `gr = dy * GLYPH_H / charH`
   - Extract `b0`, `b1`, `b2` (the row byte from each band, or 0 if band absent)
3. For each destination pixel column `dx` in `[0, charW)`:
   - Map to source glyph column: `gc = dx * GLYPH_W / charW` (always 1:1 since `charW == GLYPH_W == 8`)
   - Compose: `r = b1[gc]`, `g = b2[gc]`, `b = b0[gc]`
   - Additive blend into the output raster

The image type is `TYPE_INT_ARGB`. Non-GDDM cells stay alpha=0 (transparent), so the black terminal
background shows through cleanly. No black fill is painted — this avoids black rectangles at zero
glyph rows.

---

## 6. Known Limitations

### 6.1 Horizontal dashes
Each 8×14-pixel glyph contains only a fraction of the total image pixels (the dithered contribution
of one colour channel for one 8-column × 14-row tile). Many glyph rows are zero (no pixels lit).
When the display scale factor is close to 1× (charH ≈ GLYPH_H = 14), zero rows produce thin black
horizontal dashes visible at cell boundaries. At the original IBM 3279 resolution (~92 DPI, 14 rows ≈
0.15 mm each), these gaps were sub-pixel and invisible. At modern screen resolutions they are visible
but are authentic to the encoding.

Mitigation: `KEY_INTERPOLATION = BILINEAR` on the `g2d.drawImage()` call softens the transitions
at the g2d auto-fit scale factor.

### 6.2 Right-side artifacts
If the terminal is in auto-fit mode, the GDDM image (which is cols×charW wide = full screen width)
may show stray pixels at the right margin from cells near the GDDM set boundary. These are legitimate
glyph data at the edge of the staggered column layout and cannot be suppressed without tracking the
exact column ranges of each set.

### 6.3 Colour accuracy
The `0xFF` per-channel value used for lit pixels is a binary approximation. The original IBM 3279
used a 4-level intensity per channel (from the 3-band dither: 0, 1, 2, or 3 bands lit). Using
`0xFF` for all lit pixels produces saturated primary colours. A closer approximation would use
intensity levels `0x55 / 0xAA / 0xFF` based on how many bands light the pixel, but this was not
implemented because the test image (`SA COLOR=0xF7` only) does not provide per-cell intensity data.

---

## 7. ADMSAVE File Format Notes

An ADMSAVE file is a raw dump of the TN3270 data stream as received from a z/VM host running GDDM.
It is a flat binary file containing back-to-back structured field records, each prefixed with a
2-byte big-endian length (inclusive of the length field itself).

### Record structure
```
Offset  Size  Field
  0      2    Length (big-endian, includes these 2 bytes)
  2      1    SFID (Structured Field ID)
  3+     ...  Payload
```

### Key SFIDs observed in a GDDM raster session

| SFID | Description |
|------|-------------|
| 0x06 | GDDM raster tile (glyph bitmaps for one colour band of one character set) |
| 0x03 | Erase/Reset — clears the screen and all loaded symbol sets |
| 0x0D | Load Programmed Symbols (LSS) — loads scalable symbol set glyphs |
| 0x40 | Outbound3270DS — embeds a standard 3270 data stream (Erase Write + SA + character data) |
| 0x81 | Query Reply — host advertising terminal capabilities |

### Tile count for a full mandrill image
- 9 SFID 0x06 tiles total (3 sets × 3 bands)
- Each tile contains ~53 glyph records (190 unique screen cells per set / 3–4 tiles per set)
- Total glyph bitmaps: ~477 (each 14 bytes pixel data + 4 bytes padding)
- Total GDDM screen cells: ~570 (190 per set × 3 sets)

### Critical ordering constraint
```
SFID 0x06 tiles  →  arrive FIRST (glyph store populated)
SFID 0x40        →  arrives SECOND (contains Erase Write + SA CHARSET + character data)
```
The glyph store must survive the Erase Write embedded in SFID 0x40. See §4.
