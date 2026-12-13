# GDDM Raster Image Rendering in Claude3270

## Overview

Claude3270 supports rendering full-colour raster images delivered by IBM GDDM (Graphical Data Display
Manager) over the TN3270 protocol. This document describes the wire format, the reverse-engineering
process, the encoding model, all implementation decisions, and the known limitations of the final result.

The reference image used throughout development is the IBM GDDM "mandrill/baboon" Extended Character Set
demo — a dithered full-colour photograph of a mandrill that ships with z/VM GDDM as a demonstration of
its raster graphics capability. The source capture is `/Users/arty/baboon.admsave` (recorded from an IBM
3279 Model 3, 23 SEP 1983) and a live z/VM session captured in `tcpdump.pcap`.

---

## 1. The Wire Protocol (SFID 0x06)

GDDM delivers raster images using **Structured Field ID 0x06** ("Load PS Extended"), embedded inside a
Write Structured Field (WSF, command 0xF3) stream. The TN3270E data type for these records is 0xF3.
Each SFID 0x06 record delivers one tile of glyph bitmaps for one colour band of one character set.
A complete image requires 9 tiles (3 character sets × 3 bands).

Tiles are **sparse**: only code points with at least one lit pixel in the given band are present in the
stream. Code points with no pixels in any band are simply absent — `GddmFrameBuffer.glyphs` will have
no entry for them, and `render()` skips those cells cleanly.

### 1.1 Tile header (bytes 0–9 of payload)

| Offset | Size | Field    | Notes |
|--------|------|----------|-------|
| 0      | 1    | Marker   | `0xA1` = data tile; `0x21` = init descriptor (no glyph data, ignored) |
| 1      | 1    | Set ID   | `0xE4`, `0xE5`, or `0xE7` — which character set this tile belongs to |
| 2      | 1    | xOff     | EBCDIC code point of the **first** glyph in this tile |
| 3      | 1    | Subtype  | Always `0x04` |
| 4      | 1    | Type     | Always `0x06` |
| 5–8    | 4    | Reserved | Always `0x00000000` |
| 9      | 1    | rowBand  | Colour channel: `0x01`=Blue, `0x02`=Red, `0x04`=Green |

### 1.2 Glyph records (bytes 10+ of payload)

Immediately after the 10-byte header, glyph records follow sequentially with **no per-record header**:

```
Record size: GLYPH_H + 4 bytes  (18 bytes at GLYPH_H=14)
  Bytes  0–13 : 14 pixel rows, 1 byte per row, MSB (0x80) = leftmost pixel
  Bytes 14–17 : 4 zero padding bytes
```

The first record is for code point `xOff`, the second for `xOff+1`, and so on. The record count is
determined by walking the payload until fewer than `GLYPH_H+4` bytes remain.

### 1.3 Glyph size and SDH

The host sizes its glyph bitmaps to match the **SDH** value advertised in the terminal's Query Reply
(Character Sets, QCODE `0x84`). Claude3270 advertises `SDW=9, SDH=14`, so the host sends 14-row glyphs.
This constant is `GddmFrameBuffer.GLYPH_H = 14` and must stay in sync with the SDH in
`TN3270Session`'s Character Sets Query Reply.

**Note on font size vs glyph size**: Java's `FontMetrics.getHeight()` on macOS returns discrete values
determined by the font renderer. No standard Monospaced size produces `H=14` exactly:

| pt  | charW | charH | match? |
|-----|-------|-------|--------|
| 11  | 7     | 14    | H=14 exact, but W=7 (not 8) |
| 13  | 8     | 17    | W=8 exact, H=3 rows too tall |
| 14  | 8     | 17    | same as 13pt |
| 15  | 9     | 18    | H=4 rows too tall |

A perfect 1:1 match for both dimensions is not achievable with standard Monospaced. The rendering
strategy (§5) is designed to work correctly at any `charH`.

---

## 2. Screen Layout (from live tcpdump analysis)

The GDDM image occupies a fixed rectangular region of the terminal screen. For the mandrill demo on
a 32×80 terminal the layout is:

- **Image region**: rows 5–23, cols 21–50 (30 columns × 19 rows = 570 cells)
- **Set E4** (`0xE4`): rows 5–10 (and partial row 11)
- **Set E5** (`0xE5`): rows 11–16 (and partial rows 11, 17)
- **Set E7** (`0xE7`): rows 17–23

The image is laid out as a simple linear scan: row 5 col 21 gets the first code point (`0x41`), row 5
col 22 gets `0x42`, and so on, wrapping between sets at their boundaries. Each row of the image
consumes exactly 30 consecutive code points.

### SA CHARSET attribute

The host marks GDDM cells using `SA` (Set Attribute) orders with **attribute type `0x43`** (CHARACTER
SET), not `0x24`. Confirmed from the tcpdump trace:

```
SA CHARSET(0x43)=0xE4 @ pos=340  row=5  col=21   ← image starts here
SA CHARSET(0x43)=0xE5 @ pos=830  row=11 col=31
SA CHARSET(0x43)=0xE7 @ pos=1320 row=17 col=41
SA CHARSET(0x43)=0xE2 @ pos=1919 row=24 col=80   ← boundary reset
```

The `0xE2` values at column 80 are **boundary markers** — they reset the active charset at the end of
non-image rows. `0xE2` is not a GDDM graphic set. The emulator must distinguish GDDM graphic sets
(`0xE4`, `0xE5`, `0xE7`) from these markers; `GddmFrameBuffer.isGddmCharset()` does this.

The host also sets `SA COLOR = 0xF7` (white) for all GDDM cells. **Do not use this for pixel colour** —
it is a monochrome-terminal convention meaning "use foreground". All colour information is in the tile
rowBand (§3).

---

## 3. Colour Encoding

The three `rowBand` values map to RGB channels:

| rowBand | Band slot | Colour channel | Visual in image |
|---------|-----------|----------------|-----------------|
| `0x01`  | 0         | **Blue**        | Cheek patches   |
| `0x02`  | 1         | **Red**         | Nose/snout      |
| `0x04`  | 2         | **Green**       | Fur/background  |

This mapping was determined empirically by comparing the rendered output against the known photograph.
The band values are composited **additively** per pixel:

| Bands lit | Colour   |
|-----------|----------|
| 0x02 only | Red      |
| 0x01 only | Blue     |
| 0x04 only | Green    |
| 0x01+0x02 | Magenta  |
| 0x01+0x04 | Cyan     |
| 0x02+0x04 | Yellow   |
| 0x01+0x02+0x04 | White |

The three band bitmaps for a given `(setId, codePoint)` are stored as `bands[0..2]` in the glyph store
and composited at render time. A missing band (`null`) means no pixels for that channel — the channel
contributes 0.

### Intensity and dithering

GDDM uses **ordered dithering** to encode 4 intensity levels per pixel (0–3 bands lit). The three bands
are approximately nested: `band4 ⊇ band2 ⊇ band1`, so a pixel lit in all 3 bands is bright, in 2 is
medium, in 1 is dim, and in none is black. The dither grid means that only a fraction of pixels in each
glyph row are lit — most glyph rows contain very few non-zero bytes, and many rows are entirely zero.

---

## 4. Tile Delivery Sequence

Tiles arrive **before** the SFID `0x40` Outbound3270DS that lays down the SA CHARSET data:

```
SFID 0x06 tiles  →  arrive FIRST  (glyph store populated)
SFID 0x40        →  arrives SECOND (contains Erase Write + SA CHARSET + character data)
```

**Critical**: the glyph store must NOT be cleared on Erase Write. The Erase Write is embedded inside
SFID `0x40` and arrives after all tiles. Clearing on Erase Write would destroy all glyphs before the
charset markers are painted. Only clear on SFID `0x03` (Erase/Reset).

---

## 5. Rendering Pipeline

```
TN3270Session.processWSF()
  └─ SFID 0x06 → handleGddmRasterTile() → GddmFrameBuffer.applyTile()
  └─ SFID 0x40 → handleOutbound3270DS() → process3270Data()
       └─ Erase Write: clears screen model (NOT the glyph store)
       └─ SA CHARSET (type 0x43): sets charsets[pos] = 0xE4/E5/E7
       └─ Character data: sets rawCodes[pos] = glyph code point

TerminalPanel.paintComponent()
  Step 4a (cell loop, GDDM suppression — BEFORE background fill):
    → if isGddmCharset(cs) && gddmFrameBuffer.hasContent(): continue
    → This must precede g2d.fillRect(bg) to prevent SA COLOR=0xF7 (white)
      from painting a white rectangle that bleeds through the transparent overlay.
  Step 4b (after cell loop):
    → GddmFrameBuffer.render() → produces cols*GLYPH_W × rows*GLYPH_H ARGB image
    → drawImage() scaled to cols*charW × rows*charH with BILINEAR interpolation
```

### 5.1 Native-resolution rendering

`render()` builds an image at **native glyph resolution** (`cols*GLYPH_W × rows*GLYPH_H`), one pixel
per glyph pel, then `TerminalPanel` scales it to screen dimensions via `drawImage` with bilinear
filtering.

**Why native resolution?** An earlier approach rendered directly into a `cols*charW × rows*charH` buffer
using the row mapping `gr = dy * GLYPH_H / charH`. When `charH > GLYPH_H` (e.g. 17 vs 14), some glyph
rows were visited twice and others never, causing uneven pixel placement. Rendering 1:1 and letting
`drawImage` scale the result produces sharper, more faithful output.

### 5.2 Cell rendering

For each screen position `pos` with `isGddmCharset(charsets[pos])`:
1. Look up `bands[0..2]` by key `(cs << 8) | rawCode`
2. If no entry exists (code point absent from tiles — legitimate sparse pixel), skip: cell stays
   transparent (alpha=0), black terminal background shows through
3. For each glyph row `gr` in `[0, GLYPH_H)`:
   - Extract `b0, b1, b2` (the row byte from each band, or 0 if that band is absent)
   - If all zero, skip the row (the `continue` avoids touching the raster for blank rows)
4. For each glyph column `gx` in `[0, GLYPH_W)`:
   - Compose: `r = b1[gx]`, `g = b2[gx]`, `b = b0[gx]` (all 0x00 or 0xFF)
   - Additive blend with existing pixel (handles overlap between E4/E5/E7 at set boundaries)

The image type is `TYPE_INT_ARGB`. Non-GDDM cells have alpha=0 (fully transparent). There is no black
fill for missing cells — this would have produced opaque black rectangles over the terminal text.

### 5.3 Charset guard: isGddmCharset()

The host uses `SA CHARSET = 0xE2` as a boundary marker at the edge of non-image rows. `0xE2` is not a
GDDM graphic set. The method `GddmFrameBuffer.isGddmCharset(cs)` returns true only for `0xE4`, `0xE5`,
and `0xE7`. Both `render()` (glyph lookup) and `TerminalPanel` (suppression check) use this guard.

---

## 6. The Dashes Problem

### 6.1 Why dashes appear

The ordered dither encoding produces glyphs where **most rows are zero**. For example, in the finest
dither band (rowBand=`0x01`) at the top of the image, a typical glyph has only 2–4 non-zero rows out of
14, clustered at the bottom:

```
row 0:  00000000  ← zero
row 1:  00000000  ← zero
...
row10:  00000000  ← zero
row11:  10001001  ← lit
row12:  00110100  ← lit
row13:  01000010  ← lit
```

Each zero row in a 14-row glyph renders as a 1-pixel-high black horizontal dash across the image. With
~9 out of 14 rows being zero at the sparsest areas, the image appears heavily striped.

### 6.2 Why font size doesn't fix it

The dashes come from the glyph data itself, not from scaling. At any font size, the zero glyph rows
produce transparent (black) screen rows. Bilinear upscaling softens them slightly but doesn't eliminate
them. No standard Monospaced size produces a perfect `charH = GLYPH_H = 14` match (see §1.3).

### 6.3 Approaches tried and rejected

**Linear interpolation gap-fill** (first attempt): scanned pixel columns for transparent runs bounded
above and below by lit pixels, filled with a linear colour blend. This eliminated dashes but introduced
cross-cell smearing when runs crossed glyph cell boundaries. A cell-band-aware version (clamping runs to
`charH`-pixel bands) partially helped but could not fill runs at the top of a cell that had no lit pixel
above them — leaving many dashes untouched.

**Nearest-neighbour fill within each glyph cell** ("phosphor bloom"): after rendering, filled dark rows
between the first and last lit row of each pixel column within each cell. This eliminated most dashes but
destroyed image quality and sharpness — the dithered detail that encodes colour intensity was smeared
into solid colour bands.

**Conclusion**: the dashes are intrinsic to the ordered-dither encoding. On the original IBM 3279 CRT,
sub-pixel phosphor bloom made them invisible. On an LCD they are visible but are authentic to the data.
Removing them requires accepting a loss of sharpness.

---

## 7. The White-Background Problem

The host sets `SA COLOR = 0xF7` (white) on GDDM cells. `TerminalPanel`'s cell rendering loop
unconditionally fills the cell background before checking whether the cell is a GDDM cell:

```java
if (!bg.equals(getBackground())) {
    g2d.fillRect(x, y, charWidth, charHeight);  // ← paints WHITE rectangle
}
// ... later:
if (cs != 0 && ...) continue;                   // ← too late: white already painted
```

This caused white rectangles at transparent (zero) glyph positions, since the GDDM overlay has alpha=0
there and the white background shows through. The fix was to move the GDDM suppression `continue` to
**before** the background fill. All GDDM cells are skipped entirely — no background, no text, no glyph.
The GDDM overlay is then drawn over the unmodified terminal background in step 4b.

---

## 8. ADMSAVE Format Notes

An ADMSAVE file is a raw dump of a TN3270 session's incoming data stream from z/VM GDDM. It is a flat
binary file containing back-to-back structured field records:

```
Offset  Size  Field
  0      2    Length (big-endian, inclusive of these 2 bytes)
  2      1    SFID
  3+          Payload
```

### Key SFIDs in a GDDM raster session

| SFID | Description |
|------|-------------|
| `0x06` | GDDM raster tile (glyph bitmaps for one band/set) |
| `0x03` | Erase/Reset — clears screen and loaded symbol sets |
| `0x0D` | Load Programmed Symbols (LPS) — scalable outline glyphs |
| `0x40` | Outbound3270DS — embeds a 3270 write stream |
| `0x81` | Query Reply |

### Statistics for the mandrill capture

- **Device**: IBM 3279 Model 3, recorded 23 SEP 1983
- **Negotiated cell size**: SDW=9, SDH=14 (Claude3270 advertises the same)
- **Tiles**: 9 SFID `0x06` records × (up to) 53 glyphs each
- **Loaded glyphs**: ~280 unique (setId, codePoint) entries across all sets
- **Screen cells with charset**: 570 (30 cols × 19 rows)
- **Glyph record size**: 18 bytes (14 pixel rows + 4 zero padding)

---

## 9. Relevant Files

| File | Role |
|------|------|
| `src/com/tn3270/model/GddmFrameBuffer.java` | Glyph store and renderer |
| `src/com/tn3270/TN3270Session.java` | SFID `0x06`/`0x03`/`0x40` parsing; Query Reply SDH |
| `src/com/tn3270/ui/TerminalPanel.java` | GDDM suppression (step 4a) and overlay draw (step 4b) |
| `src/com/tn3270/constants/ProtocolConstants.java` | `ATTR_CHAR_SET = 0x43` |
| `/Users/arty/baboon.admsave` | ADMSAVE capture (SDH=14, 3279-3, 1983) |
| `tcpdump.pcap` | Live z/VM session capture (used to confirm screen layout and SA ordering) |
