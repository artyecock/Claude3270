# TN3270Session-edits.java port log

Source of ideas: `src/com/tn3270/TN3270Session-edits.java` (2-week-old branch from commit 12aa20a).
Nothing is copied wholesale; each step is ported by hand into the current `TN3270Session.java`.

## How to revert
Snapshots are stored as `.java.txt` so they are not compiled.

- Revert one step:  `cp docs/port-snapshots/TN3270Session.stepN-before.java.txt src/com/tn3270/TN3270Session.java`
  (this also discards every later step)
- Revert everything: use `TN3270Session.step0-baseline.java.txt`
- `ScreenModel.step0-baseline.java.txt` is saved in case a step touches it (the log says if it did).

Snapshots hold the state BEFORE the named step. Unrelated edits made outside this port are not tracked here.

## Steps
(see below, one entry per step)

### Step 1 - WCC restore/reset, AID reset, write start address  (DONE, not yet live-tested)
Snapshot before: `TN3270Session.step1-before.java.txt`
Changes in `TN3270Session.java` only:
- New constants `AID_NO_AID = 0x60`, `WCC_KEYBOARD_RESTORE = 0x02`; `lastAID` now starts at `0x60` (was `AID_ENTER`).
- WCC reset (0x40) no longer unlocks the keyboard or leaves insert mode. It resets the reply mode only after
  Erase/Write / Erase/Write Alternate (`applyWccReset`).
- Keyboard unlock moved to the WCC keyboard-restore bit (0x02): unlocks, resets `lastAID` to 0x60 and leaves insert
  mode (`applyWccRestore`, `leaveInsertMode`). Latched program check still keeps the keyboard locked.
- A Write with no SBA after the WCC now starts at the cursor position (was address 0).
Behaviour change to watch for live: a host Write whose WCC lacks the restore bit now LEAVES THE KEYBOARD LOCKED
until a later write with the bit, or RESET. Previously every Write unlocked it.
Checked with synthetic streams (see below), not with a live host.
  EW  WCC=C3 -> unlocked, AID 60      W WCC=00 -> stays locked, AID kept
  W   WCC=40 -> stays locked, AID kept   W WCC=02 -> unlocked, AID 60
  W   no SBA, cursor=10 -> char stored at 10
To revert just this step: `cp docs/port-snapshots/TN3270Session.step1-before.java.txt src/com/tn3270/TN3270Session.java`

### Not a port step - Character Sets Query Reply narrowed to sets 4, 5, 7  (REVERTED: sets 02-07 restored, live-tested OK)
`sendQueryResponse()` Character Sets reply is length 0x30 with loadable descriptors 04, 05, 07 (flags C0, LCID FF);
before it was sets 02-07, length 0x45. Flags B2, FORM 50 and SDW/SDH are unchanged.
This was tried because the shuttle failed live, but the cause was a stale build, not the list. Only the narrow list
has been tested live (with and without step 1). To restore the wider list: re-add the descriptors for sets 02, 03, 06 and set the length to 0x45.
RESTORED later at the user's request: the narrowing rested on a wrong guess (stale build), so descriptors for sets 02-07
(PSA-PSF if numbered from 02) are advertised again, length 0x45. Harness check: reply parses, length 0x45 = 13 + 8*7.
To narrow again: remove the 02, 03 and 06 descriptors and set the length to 0x30.

### Step 1 live result
Step 1 confirmed working live with the shuttle replay (jars with and without step 1 both displayed it).

### Not a port step - shuttle blank after a GDDM raster picture (baboon/mandrill)  (FIXED, confirmed live)
Symptom: shuttle displays repeatedly, and after the baboon the shuttle shows only the "SHUTTLE1" text.
Cause (`TerminalPanel`, per-cell loop): the "GDDM raster cell" skip tested `cs != 0 && cs != CHARSET_APL &&
gddmFrameBuffer.hasContent()`. Erase Write does not clear the GDDM frame buffer, so after the baboon `hasContent()`
stays true and EVERY loadable-set cell was skipped, including the shuttle's LCIDs C1-C6.
Fix: the skip now applies only to the GDDM sets (`GddmFrameBuffer.isGddmCharset(cs & 0xFF)`: E4, E5, E7).
Checked by headless replay of `docs/shuttle1.tcpdump` after injecting one E4 raster tile: 391 non-background pixels
before the fix (text only), 139136 after (full shuttle).
To undo: restore the condition `cs != 0 && cs != CHARSET_APL && gddmFrameBuffer != null && gddmFrameBuffer.hasContent()`.

### Step 2 - Read Modified / Read Modified All rewrite  (DONE, live-tested OK)
Snapshot before: `TN3270Session.step2-before.java.txt`
Changes in `TN3270Session.java` only:
- `sendAID(int)` (operator key) records the AID, resets reply mode on CLEAR, then calls `sendReadReply`.
- `sendAID(int, boolean readModifiedAll)` is now the host-issued read: it reports the AID it is given and does not
  change `lastAID`. (Before, it also reassigned `lastAID`, ran the scroll-back checks and sent the reply.)
- `buildReadModifiedReply(aid, readModifiedAll)` replaces the big inline reply builder:
  - Read Modified is a short read (AID byte only) for PA1, PA2, PA3, CLEAR, ATTN (X'6A') and SYSREQ. Before, ATTN sent only
    the heading (AID and cursor). Read Modified All always sends heading and data.
  - Read Modified skips protected fields with MDT on; Read Modified All includes them (as before). Before, a host-issued
    Read Modified All after PA1-3/CLEAR/SYSREQ sent only the AID byte; it now sends heading and data.
  - A field with MDT on and no data now sends `SBA addr` with nothing after it, so the host learns it was cleared.
    Before it was skipped. Only NULs are suppressed (spaces are kept), as before.
  - Embedded NULs are dropped rather than sent as spaces (unchanged from before).
  - Fields and their data wrap around the end of the buffer.
  - An unformatted buffer: ENTER/PF keys now send the non-null buffer data from address 0 (no SBA); before they sent
    only the heading (the old unformatted branch was unreachable, because PA/CLEAR returned early).
- Read Modified All command X'0E' is accepted as well as X'6E' (`CMD_READ_MODIFIED_ALL_0E`; import added).
- `AID_ATTN` import added.
Checked with a harness that drives the real `TN3270Session` with a capturing output stream (15 checks, all pass):
  ENTER and PF3 skip a protected MDT field and send an unprotected one; PA1-3, CLEAR, SYSREQ and ATTN are one byte;
  host RM after a key press with AID 60 sends data; host RMA 6E and 0E include the protected field; RMA after PA1 sends
  AID 6C plus data; RM after PA1 is a short read; an unformatted buffer sends its data from address 0 with no SBA;
  unformatted CLEAR is one byte.
Not done in this step: Read Partition (step 3). The reply-mode (character-attribute) SA orders in the Read Modified reply
are not generated, same as before; Read Buffer is untouched.
To revert just this step: `cp docs/port-snapshots/TN3270Session.step2-before.java.txt src/com/tn3270/TN3270Session.java`
(this also discards any later steps).

### Step 3 - Read Partition (SFID 01) and Erase/Reset (SFID 03)  (DONE, live-tested OK)
Snapshot before: `TN3270Session.step3-before.java.txt`
Changes in `TN3270Session.java` only:
- New constant `AID_READ_PARTITION = 0x61`.
- `sendReadBuffer()` is split: `buildReadBufferReply(aid)` builds the reply (body unchanged, only the AID byte is now a
  parameter) and `sendReadBuffer()` sends it with `lastAID`, then locks the keyboard as before.
- New `handleReadPartition` (SFID X'01'), replacing "any SFID 01 -> send the Query Reply":
  - type X'02' Query and X'03' Query List: same Query Reply as before;
  - X'F2' Read Buffer, X'F6' Read Modified, X'6E' Read Modified All: reply is AID X'88', length, X'80', partition id,
    then the same data the matching read command sends with AID X'61'; the keyboard is locked;
  - any other type: ignored (before it sent the Query Reply).
- `handleGddmEraseReset` (SFID X'03') now also does what the spec says: clears the screen, selects the default or
  alternate size from the IPZ bit (X'80' of the flags byte), and resets the reply mode to Field. It still clears the
  GDDM raster frame buffer and still does NOT touch loaded symbol sets. The window is only re-laid-out when the
  dimensions really change (a fresh model already starts at the alternate size, so for the mandrill's IPZ=1 nothing
  moves).
Checked with a harness driving the real `TN3270Session` (12 checks, models 3279-3 and 3278-4, all pass):
  Read Buffer command still replies; Read Partition F2/F6/6E replies and their length fields; partition id echoed;
  reserved type ignored; Query returns a Query Reply; Erase/Reset clears the screen and follows IPZ.
  The mandrill ADMSAVE (which contains an Erase/Reset with IPZ=1) renders pixel-for-pixel the same before and after
  this step (headless replay, same image hash).
Known limit: models whose primary and alternate size are equal (everything except the 24x80 ones) show no size change.
Not done: a negative response for a Read Partition to a partition that does not exist; partition PIDs are not tracked.
To revert just this step: `cp docs/port-snapshots/TN3270Session.step3-before.java.txt src/com/tn3270/TN3270Session.java`
(this also discards any later steps).

### Step 4 - Set Reply Mode attribute list, wire colours, field charset inheritance  (DONE, live-tested OK)
Snapshot before: `TN3270Session.step4-before.java.txt`
Changes in `TN3270Session.java` only:
- Set Reply Mode (SFID X'09') now remembers the attribute-type list of Character mode (X'02'); a new Set Reply Mode or
  `resetReplyModeToDefault()` clears it. Read Buffer in Character mode sends an SA order only for types in that list.
- Read Buffer sends colours as the wire value X'F1'-X'F7' (`colorToWire`); the model holds 1-7. Before, raw 1-7 went out.
- Read Buffer sends SFE (not SF) for every field attribute cell in Extended Field and Character mode (was Character
  mode with a non-default extended attribute only).
- Data characters (ordinary data, RA repeat char) take the charset of their field's SF/SFE type-43 attribute when no SA
  charset is active (`fieldCharsetAt` / `effectiveCharset`; the field is found with `screenModel.findFieldStart`).
Checked: javac clean; harness driving the real `TN3270Session` (Read Buffer in Field, Extended Field and Character mode
  with lists 41/42/43, 42 and 41; colour sent as F2/F4; list cleared by a following Set Reply Mode):
  all as expected. Headless replay of `docs/shuttle1.tcpdump` and `docs/mandrill.admsave` through the real session
  gives a byte-identical screen model (chars, charsets, colours, highlights, attributes) before and after this step.
To revert just this step: `cp docs/port-snapshots/TN3270Session.step4-before.java.txt src/com/tn3270/TN3270Session.java`
(this also discards any later steps).

### Step 5 - Erase All Unprotected rewrite  (DONE, live-tested OK)
Snapshot before: `TN3270Session.step5-before.java.txt`
Changes in `TN3270Session.java` only (`eraseAllUnprotected`):
- Protection is computed with wrap-around (the field in force at address 0 comes from the last attribute position), so
  unprotected data before the first attribute is erased, and unformatted buffers are treated as unprotected.
- MDT is reset in UNPROTECTED fields only (protected fields keep theirs).
- Cursor homes to the first character of the first unprotected field (address 0 if there is none).
- `lastAID` is reset to `AID_NO_AID` (X'60').
- Keyboard unlocks unless a program check is latched (unchanged).
- Still clears character, charset, colour and highlight of every unprotected position (unchanged).
Checked: javac clean; harness driving the real `TN3270Session` (protected/unprotected fields with MDT, all-protected
  buffer, unformatted buffer, wrap-around field): 9 checks, all pass (data erased/kept, MDT, cursor, AID, keyboard).
To revert just this step: `cp docs/port-snapshots/TN3270Session.step5-before.java.txt src/com/tn3270/TN3270Session.java`
(this also discards any later steps).

### Not a port step - Read Buffer lost loadable-set / GDDM glyph codes  (FIXED, live-tested OK)
Symptom (`docs/trace.txt`, streams 294-347): the mandrill displays after #294-#334; a Read Buffer (#338) and the host's
replay of the reply (#347) shows large gaps in the image.
Cause: `buildReadBufferReply` encoded every data cell from its decoded character (`chars[i]` -> `ASCII_TO_EBCDIC`). For
cells in a loadable set or GDDM set (charset not 0 and not APL) the byte is a glyph index, and many indexes (X'41'-X'4A',
X'51'-X'59', X'62'-X'6A', ...) have no character translation, so they were sent as X'00' (X'4A' came back as X'BA').
The Character Set Query Reply and the symbol sets were not involved; nothing clears the sets.
Fix: for cells with a charset other than 0 and APL, send the stored raw code (`screenModel.getRawCodes()`). Every erase
path (EUA, EAU, PT null fill, Erase Write) resets the charset to 0, so these cells always hold a live raw code.
Checked: headless replay of the trace's inbound records (#98-#338) through the real session reproduced the trace's
Read Buffer reply byte-for-byte (2920 bytes) and, when it was fed back as an Erase/Write Alternate, 297 of 582
graphic cells came back wrong. With the fix, 0 of 582 differ (charset and raw code).
To undo: remove the `cs != 0 && cs != CHARSET_APL` branch in `buildReadBufferReply`.

### Not a port step - Character Sets Query Reply: single- vs triple-plane flags  (DONE, live-tested OK)
Snapshot before: `TN3270Session.qrflags-before.java.txt`
`sendQueryResponse()` Character Sets descriptors for sets 02, 03 and 06 changed from FLAGS C0 (LOAD + TRIPLE) to 80 (LOAD
only); 04, 05 and 07 stay C0. Length (0x45), set list, FORM, SDW/SDH and everything else are unchanged.
Basis: GA33-3056-0 p.6-2 (3279 with PS-2 + PS-4: three single-plane and three triple-plane stores); GA23-0059 Character Set
Descriptors (bit 0 LOAD, bit 1 TRIPLE); the mandrill loads three colour planes into RWS 4, 5 and 7. Which of the PS-4 stores is
the single-plane one is INFERRED from that capture (the manual does not number them).
Checked: javac clean; built the reply with the real session for 3279-3, 3279-2 and 3278-2 before and after: 296 bytes each,
exactly three bytes differ (C0 -> 80 at the SET 02, 03 and 06 flags), identical for all three models.
To undo: `cp docs/port-snapshots/TN3270Session.qrflags-before.java.txt src/com/tn3270/TN3270Session.java` (also discards any later change).

### Not a port step - Colour planes for ordinary loadable symbol sets  (DONE, baboon and shuttle confirmed unaffected live; colour-plane drawing not exercised live)
Snapshots before: `TN3270Session.colorplanes-before`, `SymbolSetRegistry.colorplanes-before`, `TerminalPanel.colorplanes-before` (.java.txt)
- `TN3270Session.handleLoadProgrammedSymbols`: reads the extended-form COLOR byte (offset 12, when LEXT >= 6) and passes it to
  the registry. Reserved values are treated as 0 (all planes).
- `SymbolSetRegistry`: keeps three planes (blue, red, green) per code point plus the ORed shape used by `glyph()`. A load with
  COLOR 0/omitted puts the same image in all planes. `planeGlyphs()` returns planes only when they differ; `planeRgb()` gives a
  pel's neutral colour. `clearSet`/`clearAll` clear the planes.
- `TerminalPanel` LSS overlay: when the cell's effective colour is neutral (extColors 7, character or field) and the glyph has
  separate planes, each pel is coloured from its planes (reverse complements them); otherwise the old path runs unchanged.
Basis: GA23-0059 Load PS COLOR and the colour-processing rules; GA33-3056-0 chapter 7.
Checked: javac clean. Through the real Load PS handler, the mandrill loaded under LCIDs D4/D5/D7 (not the GDDM sets) gives
  the same colour as `GddmFrameBuffer.render` for all 570 cells / 61,560 pels, and the same ORed shape. Shuttle: 1,113 glyphs
  identical (SHA-256) before and after, none on the plane path. Edge cases (per-plane loads, single-plane override of an
  all-planes load, CLEAR, reserved COLOR, basic form, reverse): 16 checks pass. The panel's paint code itself was not run
  headless (compiled and reviewed only).
Not done: negative response / rejection for plane loads into single-plane stores (RWS 2, 3, 6).
To undo: copy the three `colorplanes-before` snapshots back over `TN3270Session.java`, `model/SymbolSetRegistry.java` and `ui/TerminalPanel.java`.

### DEFERRED - Write-time glyph capture
A cell keeps only charset + code point and the glyph is looked up at paint time, so reloading a code point changes symbols already
displayed. A third-party description says a real 3279 keeps the glyph a cell was written with; GA33-3056-0 and GA23-0059 do not
say. Matters for pictures needing more than the 1,140 symbols six stores hold (host reloads a store mid-picture). Not started.
Also recorded in GDDM-RASTER-RENDERING.md section 10.3.
