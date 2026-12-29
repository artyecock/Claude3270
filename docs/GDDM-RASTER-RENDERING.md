# GDDM Raster Image Rendering in Claude3270

## Overview

Claude3270 supports rendering full-colour raster images delivered by IBM GDDM (Graphical Data Display
Manager) over the TN3270 protocol. This document describes the wire format, the reverse-engineering
process, the encoding model, all implementation decisions, and the known limitations of the final result.

The reference image used throughout development is the IBM GDDM "mandrill/baboon" Extended Character Set
demo — a dithered full-colour photograph of a mandrill that ships with z/VM GDDM as a demonstration of
its raster graphics capability. The source capture is `docs/mandrill.admsave` (a GDDM FSSAVE object
recorded from an IBM 3279 Model 3, 23 SEP 1983) and a live z/VM session captured in `tcpdump.pcap`.

The wire format is the 3270 **Load PS** (Load Programmed Symbols) structured field, type 1 (18-byte)
cell form. It is described in the GDDM Base Application Programming Reference (SC33-0868), chapter 8
"Symbol set formats", Table 14, and in the 3179-G Description (GA18-2261), section 3.3.1.

---

## 1. The Wire Protocol (SFID 0x06)

GDDM delivers raster images using **Structured Field ID 0x06** ("Load PS Extended"), embedded inside a
Write Structured Field (WSF, command 0xF3) stream. The TN3270E data type for these records is 0xF3.
Each SFID 0x06 record delivers one tile of glyph bitmaps for one colour plane of one character set.
A complete image requires 3 character sets × 3 colour planes. In the ADMSAVE capture these are sent as
40 data tiles of up to 54 glyphs each, covering code points 0x41–0xFE (190 per plane).

Code points absent from the tiles have no entry in `GddmFrameBuffer.glyphs`, and `render()` skips those
cells cleanly. (The ADMSAVE capture itself contains every code point for every set and plane.)

### 1.1 Tile header (bytes 0–9 of payload)

| Offset | Size | Field    | Notes |
|--------|------|----------|-------|
| 0      | 1    | Flags    | `0xA1` = data tile (extended form, type 1). `0x21` = basic form (bytes 0–3 only), no glyph data, ignored |
| 1      | 1    | LCID     | Local character set ID: `0xE4`, `0xE5`, or `0xE7` — which character set this tile belongs to |
| 2      | 1    | CP0      | EBCDIC code point of the **first** glyph in this tile |
| 3      | 1    | RWS      | PS store number: `0x04` for E4, `0x05` for E5, `0x07` for E7 |
| 4      | 1    | LEXT     | Length of extended parameters, always `0x06` |
| 5      | 1    | EXTFLAGS | `0x00` in the capture |
| 6      | 1    | P        | Cell width in the dot matrix; `0` means "use the device cell size" |
| 7      | 1    | Q        | Cell height in the dot matrix; `0` means "use the device cell size" |
| 8      | 1    | SUBSN    | `0x00` (one-byte codes) |
| 9      | 1    | COLOR    | Colour plane: `0x01`=Blue, `0x02`=Red, `0x04`=Green |

(Earlier versions of this document called bytes 3–4 "subtype 0x04 / type 0x06" and bytes 5–8 "reserved".
Those labels were wrong: RWS varies with the set, and LEXT/P/Q/SUBSN are the extended parameters of the
Load PS header.)

### 1.2 Glyph records (bytes 10+ of payload)

Immediately after the 10-byte header, glyph records follow sequentially with **no per-record header**.
Each is a type 1 (18-byte) cell:

```
Record size: 18 bytes
  Bytes  0–1  : 16-bit vertical slice, big-endian. Bit 15 = top row.
                This is pixel column 0 (the LEFTMOST column) of the 9-wide cell.
  Bytes  2–13 : 12 row bytes (rows 0–11). MSB (0x80) = pixel column 1, LSB = pixel column 8.
  Bytes 14–17 : 4 zero bytes (for a 9x12 cell)
```

The first record is for code point `CP0`, the second for `CP0+1`, and so on. The record count is
determined by walking the payload until fewer than 18 bytes remain.

The cell is therefore **9 pixels wide**: 1 column from the vertical slice plus 8 from the row bytes. An
earlier version of the decoder read bytes 0–13 as 14 row bytes and drew only 8 columns. That shifted every
row by two and dropped the 9th column (see §6).

### 1.3 Glyph size

The tile does not carry the cell size: P and Q are 0, which means "device default". The ADMSAVE capture is
from a 9x12 device (GDDM Table 4 lists the 3279 models 2B and 3B at 9x12), so `GddmFrameBuffer` uses
`GLYPH_W = 9` and `DEFAULT_GLYPH_H = 12`. The record stride is 18 bytes (`2 + glyphHeight + recordPad`).

`GddmFrameBuffer.render()` produces an image at native glyph resolution, which `TerminalPanel` scales to
`cols*charWidth × rows*charHeight` (§5.1), so the on-screen font size does not have to match the glyph size.

**Advertised cell size:** `TN3270Session` advertises the real device cell for the emulated model in the
Usable Area and Character Sets Query Replies, from the `CELLS` table (GDDM Table 4): 9x12 for 3279-2/-3
and 3278-4/-5, 9x16 for 3278-2/-3 and 3290. It no longer depends on the font or window size. The same
height is passed to `GddmFrameBuffer`, whose type 1 records are always 18 bytes (2-byte slice + 16 row
bytes, so the zero pad is `16 - height`). Not yet verified against a live host: 3278-5 (not in the GDDM
table, 9x12 assumed) and the 9x16 case.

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
COLOR plane (§3).

---

## 3. Colour Encoding

The three COLOR plane values map to RGB channels:

| COLOR  | Band slot | Colour channel | Visual in image |
|--------|-----------|----------------|-----------------|
| `0x01` | 0         | **Blue**        | Cheek patches   |
| `0x02` | 1         | **Red**         | Nose/snout      |
| `0x04` | 2         | **Green**       | Fur/background  |

This mapping was first determined empirically by comparing the rendered output against the known
photograph. It agrees with the COLOR field of the Load PS header in the GDDM manual (Table 14:
bit pattern `001` = blue plane, `010` = red, `100` = green). The planes are composited **additively**
per pixel:

| Planes lit | Colour   |
|------------|----------|
| 0x02 only | Red      |
| 0x01 only | Blue     |
| 0x04 only | Green    |
| 0x01+0x02 | Magenta  |
| 0x01+0x04 | Cyan     |
| 0x02+0x04 | Yellow   |
| 0x01+0x02+0x04 | White |

The three plane bitmaps for a given `(setId, codePoint)` are stored as `bands[0..2]` in the glyph store
and composited at render time. A missing plane (`null`) means no pixels for that channel — the channel
contributes 0.

### Intensity and dithering

GDDM uses **ordered dithering** to encode 4 intensity levels per pixel (0–3 bands lit). The three bands
are approximately nested: `band4 ⊇ band2 ⊇ band1`, so a pixel lit in all 3 bands is bright, in 2 is
medium, in 1 is dim, and in none is black. The result is a dense, noisy dither pattern. (A previous
version of this section said that most glyph rows were nearly empty; that was an artefact of the
mis-decoding described in §1.2 and §6.)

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
    → GddmFrameBuffer.render() → produces cols*GLYPH_W × rows*glyphHeight ARGB image
    → drawImage() scaled to cols*charW × rows*charH with BILINEAR interpolation
```

### 5.1 Native-resolution rendering

`render()` builds an image at **native glyph resolution** (`cols*GLYPH_W × rows*glyphHeight`, i.e.
9 × 12 pixels per cell by default), one pixel per glyph pel, then `TerminalPanel` scales it to screen
dimensions via `drawImage` with bilinear filtering.

**Why native resolution?** An earlier approach rendered directly into a `cols*charW × rows*charH` buffer
using the row mapping `gr = dy * glyphHeight / charH`. When `charH > glyphHeight` (e.g. 17 vs 12), some
glyph rows were visited twice and others never, causing uneven pixel placement. Rendering 1:1 and letting
`drawImage` scale the result produces sharper, more faithful output.

### 5.2 Cell rendering

For each screen position `pos` with `isGddmCharset(charsets[pos])`:
1. Look up `bands[0..2]` by key `(cs << 8) | rawCode`
2. If no entry exists (code point absent from tiles), skip: cell stays
   transparent (alpha=0), black terminal background shows through
3. For each glyph row `gr` in `[0, glyphHeight)`:
   - Build a 9-bit pixel row for each band with `rowBits()`: bit 8 (leftmost pixel) comes from the
     vertical slice (`slice >> (15 - gr) & 1`), bits 7–0 from row byte `gr`. A missing band gives 0.
   - If all three bands are zero, skip the row (the `continue` avoids touching the raster for blank rows)
4. For each glyph column `gx` in `[0, GLYPH_W)` (mask `0x100 >> gx`):
   - Compose: `r = b1[gx]`, `g = b2[gx]`, `b = b0[gx]` (all 0x00 or 0xFF)
   - Additive blend with existing pixel (handles overlap between E4/E5/E7 at set boundaries)

The image type is `TYPE_INT_ARGB`. Non-GDDM cells have alpha=0 (fully transparent). There is no black
fill for missing cells — this would have produced opaque black rectangles over the terminal text.
Pixels with no plane lit are also transparent, so the image looks washed out if viewed on a white
background; on black it shows the intended picture.

### 5.3 Charset guard: isGddmCharset()

The host uses `SA CHARSET = 0xE2` as a boundary marker at the edge of non-image rows. `0xE2` is not a
GDDM graphic set. The method `GddmFrameBuffer.isGddmCharset(cs)` returns true only for `0xE4`, `0xE5`,
and `0xE7`. Both `render()` (glyph lookup) and `TerminalPanel` (suppression check) use this guard.

---

## 6. The Dashes Problem (resolved)

### 6.1 Cause

The emulator originally showed horizontal black dashes across the image, plus (when viewed unscaled)
vertical seams at every cell boundary. The cause was the glyph decoder, not the dither:

- The decoder read each 18-byte record as 14 row bytes followed by 4 padding bytes. The first two bytes
  are actually the 16-bit vertical slice, so every row was displaced by two and the last two real rows
  were dropped. Rows of the slice, shifted into the row positions, looked like mostly-empty rows, which
  rendered as black dashes.
- The decoder drew 8 columns per cell. The 9th pixel column (the leftmost, from the slice) was never
  drawn, which produced the vertical seams.

Decoding the slice as column 0 and the 12 row bytes as columns 1–8 (§1.2) removes both. Verified by
decoding `docs/mandrill.admsave` through `GddmFrameBuffer` and comparing every pixel against an
independent decode: the 270×228 image is identical, with no dashes or seams.

### 6.2 Approaches tried and rejected (historical)

While the cause was still believed to be the dither encoding, two fixes were tried and abandoned. Both
treated a symptom and degraded the image:

**Linear interpolation gap-fill**: scanned pixel columns for transparent runs bounded above and below by
lit pixels, filled with a linear colour blend. This removed dashes but introduced cross-cell smearing.

**Nearest-neighbour fill within each glyph cell** ("phosphor bloom"): filled dark rows between the first
and last lit row of each pixel column within each cell. This removed most dashes but destroyed sharpness.

Neither is needed any more.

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

An ADMSAVE file is a GDDM stored object written by the FSSAVE call (GDDM manual, chapter 9 "GDDM object
file formats" and "ADMSAVE files" in chapter 4). It is **not** a raw dump of a session's data stream. It
is a sequence of fixed 400-byte records:

```
Each record (400 bytes):
  Offset  Size  Field
    0      8    Object name (EBCDIC)
    8      8    Object type: "ADMSAVE " (EBCDIC)
   16      4    Record sequence number, starting at 1 (big-endian)
   20    380    Header information (record 1) or object data (records 2..n)
```

Record 1 is the header: GDDM version/release, object major/minor type, the date and time stored (an
EBCDIC string such as `23 SEP 1983  3:01 PM` at offset 52), and a user-comment length. The 380-byte data
fields of records 2..n are concatenated into one stream of **length-prefixed blocks**:

```
Block:   2-byte length (big-endian, inclusive of these 2 bytes), then the block body
Body:    for data blocks, X'F3' (the WSF command) followed by structured fields
Structured field:  2-byte length (inclusive), 1-byte SFID, payload
```

The first block is a short (68-byte) header block with no `F3`; the rest are `F3` blocks. A block
boundary falls between tiles, which is why the `03 dc f3` triplet appears between them.

### Key SFIDs in a GDDM raster session

| SFID | Description |
|------|-------------|
| `0x06` | Load PS. LCID `E4`/`E5`/`E7` = GDDM raster tile (glyph bitmaps for one colour plane of one set); any other LCID = ordinary loadable symbol set (section 10) |
| `0x03` | Erase/Reset — clears the GDDM raster frame buffer (it does not clear loadable symbol sets) |
| `0x40` | Outbound3270DS — embeds a 3270 write stream |
| `0x81` | Query Reply |

### Statistics for the mandrill capture

- **Object**: `ADMSAVE`, 86 records of 400 bytes (34,400 bytes), GDDM version 3.0
- **Device**: IBM 3279 Model 3 (9x12 cell), recorded 23 SEP 1983
- **Blocks**: 34; structured fields: 1 × SFID `0x03`, 41 × SFID `0x06`, 1 × SFID `0x40`
- **Data tiles**: 40, of up to 54 glyphs each
- **Glyph planes**: 1,710 (570 cells × 3 colour planes)
- **Screen cells with charset**: 570 (30 cols × 19 rows)
- **Glyph record size**: 18 bytes (2-byte slice + 12 row bytes + 4 zero bytes)
- **Rendered size**: 270 × 228 pixels (30 × 9 by 19 × 12)

---

## 9. Relevant Files

| File | Role |
|------|------|
| `src/com/tn3270/model/GddmFrameBuffer.java` | Glyph store and renderer |
| `src/com/tn3270/model/SymbolSetRegistry.java` | Loadable symbol set (LSS) glyph store |
| `src/com/tn3270/TN3270Session.java` | SFID `0x06`/`0x03`/`0x40` parsing; `handleLoadProgrammedSymbols`; Query Reply SDH and Character Sets |
| `src/com/tn3270/ui/TerminalPanel.java` | GDDM suppression (step 4a) and overlay draw (step 4b); LSS glyph overlay |
| `src/com/tn3270/constants/ProtocolConstants.java` | `ATTR_CHAR_SET = 0x43` |
| `docs/mandrill.admsave` | ADMSAVE capture (9x12, 3279-3, 1983) |
| `docs/admb1a04.pdf` | GDDM Base Application Programming Reference (SC33-0868): symbol set and object file formats |
| `tcpdump.pcap` | Live z/VM session capture (used to confirm screen layout and SA ordering) |
| `docs/shuttle1.tcpdump` | tcpdump text capture of a host loading six ordinary loadable sets (LCID `C1`-`C6`) |
| `docs/GA23-0059-4_3270_Data_Stream_Programmers_Reference_Dec88.pdf` | 3270 Data Stream Programmer's Reference: Load PS (chapter 5) and Character Sets Query Reply (chapter 6) |

---

## 10. Loadable Symbol Sets (LSS)

Load PS (SFID `0x06`) is also how a host loads an ordinary loadable symbol set. The wire format is the
same as the GDDM raster tile (section 1); only the LCID differs. `TN3270Session` routes a Load PS to
`GddmFrameBuffer` when the LCID is `E4`, `E5` or `E7` and to `SymbolSetRegistry` for any other LCID.

### 10.1 What is supported

- **Load PS type 1** (basic or extended form): 18-byte records, each a 2-byte vertical slice
  plus row bytes, 9 pels wide. This is decoded by `SymbolSetRegistry.loadType1`, which reuses
  `GddmFrameBuffer.rowBits`, so LSS and GDDM glyphs decode identically.
- **Load PS type 3**: row-loaded LW x LH bits, with LW and LH taken from the extended header.
- **Extended header**: the parameter block is skipped by its length, and the self-defining parameters
  (SDPP, ended by `02 FF`) are skipped when present.
- **CLEAR flag** (`0x40`) clears the target LCID. LCID `FF` ("free") is ignored.
- **Persistence**: loaded sets survive Erase/Write. GA23-0059's Erase/Write description does not
  list them, and Load PS has its own CLEAR flag. (Clearing them on Erase/Write blanked the
  `shuttle1` capture, which loads its sets and then sends an Erase/Write with the screen data.)
- **Rendering**: cells whose character set attribute names a loaded LCID are drawn into one
  native-resolution image (`cols x 9` by `rows x 12`), coloured by each cell's foreground, and stretched
  over the text grid once with bilinear filtering. Drawing each 9x12 glyph separately into a
  font-derived cell (for example 8x17) dropped and repeated pel rows and columns at every cell edge and
  showed as a grid of faint lines.
- The vertical-bar substitution in `TerminalPanel` is skipped for loadable-set cells, because code
  `4F`/`6A` is image data there.

### 10.2 Query Reply (Character Sets)

`sendQueryResponse()` advertises, per GA23-0059 chapter 6:

| Field | Value | Meaning |
|-------|-------|---------|
| Flags | `B2` | ALT (GE), LOADABLE, EXT, GF |
| SDW / SDH | `cellFor(model)` | the real cell, for example 9x12 for a 3279-3 |
| FORM | `50 00 00 00` | Load PS types 1 and 3 |
| DL | 7 | descriptor length |
| Descriptors | sets `00`, `01` (APL), `02`-`07` | `02`-`07` are loadable, LCID `FF` (free). `04`, `05`, `07` are triple-plane (FLAGS `C0`); `02`, `03`, `06` are single-plane (FLAGS `80`). |

Sets 2 to 7 were chosen from captures: `shuttle1` loads LCIDs `C1`-`C6` into RWS 2-7, and the mandrill
tiles use RWS 4, 5 and 7. GA33-3056-0 (p.6-2) says a 3279 with PS-2 and PS-4 has six stores, three single-plane and three triple-plane. The mandrill loads three colour planes into RWS 4, 5 and 7, so those are the triple-plane stores and 2, 3 and 6 the single-plane ones. The manual does not number the stores, so that split is inferred from the capture.

### 10.3 Known unsupported items

None of these has been exercised by a capture, so none is tested.

| Item | What happens now |
|------|------------------|
| **Single-plane stores and COLOR** | A Load PS that names one plane (COLOR 1, 2 or 4) into a single-plane store (RWS 2, 3, 6) should be rejected with a negative response (GA23-0059). It is accepted, and a reserved COLOR value (not 0, 1, 2, 4) is treated as 0 (all planes). |
| **Glyphs are looked up when painted** | A cell stores only its charset and code point. If a host reloads a code point that is already displayed, those cells change to the new glyph. GA33 and GA23-0059 do not say what a real device does; a third-party description says displayed symbols keep the glyph they were written with. **Deferred:** capture the glyph (or a version of it) with the cell at write time. This matters for pictures needing more than the 1,140 symbols six stores can hold. |
| **RWS to LCID mapping** | The registry is keyed by LCID only. The RWS number is not recorded, so reassigning an RWS slot to a new LCID leaves the old LCID's glyphs loaded. MULTID is ignored. |
| **Format types 2, 4, 5, 6, 8** | Ignored silently, with no log and no negative response. The Query Reply FORM field does not advertise them. GA23-0059 expects a negative response with sense X'1001' or X'1005'; the emulator sends none. |
| **Glyph smaller than the slot** | GA23-0059 places a smaller LW x LH at the top left of the slot and clears the rest. This is not done; the glyph is simply drawn at its own size. |
| **Per-set slot size (MS, SW, SH)** | Not advertised or honoured. All sets use SDW x SDH. |
| **Mixed glyph sizes** | The first glyph drawn sets the size of the screen's LSS image; larger glyphs are clipped, not scaled. |
| **2-byte character sets** | CH2 and the SUBSN fields are not supported. |
| **Cell aspect** | The panel's font-derived cell (for example 8x17) is not the 9x12 device cell, so the stretched LSS image can have a slightly different aspect from the real device. |

### 10.4 Colour planes

A Load PS to an ordinary loadable set honours the COLOR field (extended form, byte 12): 1 loads the blue plane, 2 the red, 4 the green; 0 or omitted loads all three (GA23-0059 Load PS; GA33-3056-0 chapter 7). `SymbolSetRegistry` keeps the three planes per code point and also the planes ORed together.

| Cell colour | A triple-plane glyph is drawn |
|-------------|-------------------------------|
| Neutral (SA/SFE colour `F7`, character or field) | Each pel takes its colour from its planes at full intensity, overlapping planes adding (blue + green = turquoise), as `GddmFrameBuffer` does. Reverse video complements each plane. Underscore is drawn in white. |
| Any other colour, or no colour attribute | The planes ORed into one shape, drawn in the cell colour (as for a single-plane set). |

A glyph loaded with no COLOR field (including all basic-form loads, such as the shuttle) has the same image in all three planes, so it takes the old single-plane path unchanged. The GDDM sets `E4`, `E5` and `E7` still go through `GddmFrameBuffer`, which always shows plane colours.

### 10.5 Verification status

| Item | Status |
|------|--------|
| Type 1 load and render of six sets (`shuttle1`) | Replayed through `TN3270Session` headless, and confirmed in the live emulator |
| Character Sets Query Reply with Load PS advertised | Compiled; byte layout checked by hand against GA23-0059. Not seen on the wire against a host. |
| Type 3, extended header and SDPP skipping, CLEAR | Implemented; no capture exercises them |
| Colour planes (COLOR field, neutral F7) | Implemented (section 10.4). Checked headless against the mandrill, not against a live triple-plane host |
