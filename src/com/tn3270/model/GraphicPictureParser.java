
package com.tn3270.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Parser for the IBM 3179-G Graphic Picture structured field (0F10).
 *
 * This parser handles the Graphic Picture envelope, Begin Segment commands, and
 * a deliberately limited set of 3179-G drawing orders.
 *
 * It does not render graphics or interpret GDDM files.
 */
public final class GraphicPictureParser {

	private static final int SFID_0F = 0x0F;
	private static final int SFID_GRAPHIC_PICTURE = 0x10;

	private static final int HEADER_LENGTH = 7;
	private static final int BEGIN_SEGMENT = 0x70;
	private static final int SEGMENT_HEADER_LENGTH = 14;

	private GraphicPictureParser() {
	}

	public static Picture parse(byte[] data, int offset, int length) {
		if (data == null)
			throw new IllegalArgumentException("Null structured field");

		// checkRange(data, offset, length);
		if (offset < 0 || length < 2 || offset > data.length || length > data.length - offset) {
			throw new IllegalArgumentException("Invalid input range");
		}

		if (length < HEADER_LENGTH)
			throw error("Graphic Picture header truncated", offset);

		int declaredLength = ((data[offset] & 0xFF) << 8) | (data[offset + 1] & 0xFF);

		if (declaredLength != length) {
			throw new IllegalArgumentException("Structured field length mismatch");
		}

		if (u8(data, offset + 2) != SFID_0F || u8(data, offset + 3) != SFID_GRAPHIC_PICTURE)
			throw error("Not a Graphic Picture structured field", offset + 2);

		int partitionId = u8(data, offset + 4);
		int flags = u8(data, offset + 5);
		int reserved = u8(data, offset + 6);

		if (partitionId != 0)
			throw error("Unsupported Graphic Picture partition ID", offset + 4);

		// Bits 0-1: spanning. Bit 2: interpretation mode.
		// Bits 3-7 are reserved.
		if ((flags & 0xF8) != 0)
			throw error("Reserved Graphic Picture flag bits are nonzero", offset + 5);

		int interpretationMode = (flags >>> 2) & 1;

		// The 3179-G manual documents immediate mode.
		if (interpretationMode != 0)
			throw error("Unsupported Graphic Picture interpretation mode", offset + 5);

		if (reserved != 0)
			throw error("Graphic Picture reserved byte is nonzero", offset + 6);

		int spanningFlag = flags & 0x03;
		List<Segment> segments = new ArrayList<>();

		int pos = offset + HEADER_LENGTH;
		int end = offset + length;

		while (pos < end) {
			if (u8(data, pos) != BEGIN_SEGMENT)
				throw error("Expected Begin Segment command", pos);

			Segment segment = parseSegment(data, pos, end);
			segments.add(segment);

			pos = segment.nextOffset;
		}

		return new Picture(partitionId, spanningFlag, interpretationMode, segments);
	}

	private static Segment parseSegment(byte[] data, int pos, int end) {
		if (pos + 2 > end)
			throw error("Truncated Begin Segment command", pos);

		if (u8(data, pos) != BEGIN_SEGMENT)
			throw error("Invalid Begin Segment command", pos);

		int parameterLength = u8(data, pos + 1);

		if (parameterLength != 0x0C)
			throw error("Invalid Begin Segment parameter length", pos + 1);

		int headerEnd = pos + 2 + parameterLength;

		if (headerEnd > end)
			throw error("Truncated Begin Segment header", pos);

		byte[] name = copy(data, pos + 2, 4);
		int flags1 = u8(data, pos + 6);
		int flags2 = u8(data, pos + 7);
		// Preserve both flag bytes. Bits not explicitly defined by the
		// 3179-G specification are ignored, not rejected.

		int segmentLength = u16(data, pos + 8);
		byte[] predecessorSuccessor = copy(data, pos + 10, 4);

		boolean invisible = (flags1 & 0x01) != 0;
		boolean highlighted = (flags1 & 0x10) != 0;

		boolean chained = (flags2 & 0x01) == 0;
		boolean prologue = (flags2 & 0x08) != 0;

		int appendMode = (flags2 >>> 5) & 0x03;
		boolean noSegmentData = (flags2 & 0x80) != 0;

		// if (noSegmentData && segmentLength != 0)
		// throw error("No-data segment has nonzero segment length", pos + 8);

		int dataStart = headerEnd;
		int dataEnd = dataStart + segmentLength;

		if (dataEnd < dataStart || dataEnd > end)
			throw error("Begin Segment data exceeds Graphic Picture boundary", pos + 8);
		System.out.printf("Begin Segment: pos=%d headerEnd=%d segmentLength=%d dataStart=%d dataEnd=%d%n", pos,
				headerEnd, segmentLength, dataStart, dataEnd);
		System.out.println("Segment data:");
		for (int i = dataStart; i < dataEnd; i++) {
			System.out.printf("%02X ", data[i] & 0xFF);
			if ((i - dataStart + 1) % 16 == 0)
				System.out.println();
		}
		System.out.println();
		List<Order> orders = noSegmentData ? Collections.emptyList() : parseOrders(data, dataStart, dataEnd);

		return new Segment(name, flags1, flags2, segmentLength, predecessorSuccessor, orders, dataEnd);
	}

	private static List<Order> parseOrders(byte[] data, int start, int end) {
		List<Order> orders = new ArrayList<>();
		int pos = start;

		while (pos < end) {
			int code = u8(data, pos);
			int orderStart = pos;
			int operandStart;
			int operandLength;

			// System.out.printf("Order: code=%02X pos=%d remaining=%d%n", code, pos, end -
			// pos);
			switch (code) {
			case 0x00:
				// No Operation: one byte.
				operandStart = pos + 1;
				operandLength = 0;
				pos++;
				break;

			case 0x04:
				// Segment Characteristics.
				// 04 LEN CHID PARAMETERS...
				// Treated as NOP by the IBM 3179-G.

				requireBytes(pos, 2, end, "Truncated Segment Characteristics order");

				int characteristicsLength = u8(data, pos + 1);

				// At least one byte is required for CHID.
				if (characteristicsLength < 1) {
					throw error("Invalid Segment Characteristics length", pos + 1);
				}

				requireBytes(pos, 2 + characteristicsLength, end, "Truncated Segment Characteristics operands");

				operandStart = pos + 2;
				operandLength = characteristicsLength;
				pos += 2 + characteristicsLength;
				break;

			case 0x0A:
			case 0x28:
				// Set Color / Set Pattern: one-byte operand.
				operandStart = pos + 1;
				operandLength = 1;
				pos += 2;
				break;

			case 0x18:
			case 0x19:
				// Set Line Type / Set Line Width:
				// 18/19 01 VALUE
				requireBytes(pos, 2, end, "Truncated Line Attribute order");

				if (u8(data, pos + 1) != 1) {
					throw error("Invalid Line Attribute order length", pos + 1);
				}

				requireBytes(pos, 3, end, "Truncated Line Attribute operands");

				operandStart = pos + 2;
				operandLength = 1;
				pos += 3;
				break;

			case 0x22:
				// Set Arc Parameters:
				// 22 08 P Q R S
				// Four 16-bit axis parameters.
				requireBytes(pos, 2, end, "Truncated Set Arc Parameters order");

				int arcParameterLength = u8(data, pos + 1);

				if (arcParameterLength != 8) {
					throw error("Invalid Set Arc Parameters length", pos + 1);
				}

				requireBytes(pos, 2 + arcParameterLength, end, "Truncated Set Arc Parameters operands");

				operandStart = pos + 2;
				operandLength = arcParameterLength;
				pos += 2 + arcParameterLength;
				break;

			case 0x26:
				// Set Extended Color:
				// 26 02 COLOR-HIGH COLOR-LOW

				requireBytes(pos, 2, end, "Truncated Set Extended Color order");

				int dataLength = u8(data, pos + 1);

				if (dataLength != 2) {
					throw error("Invalid Set Extended Color length", pos + 1);
				}

				requireBytes(pos, 2 + dataLength, end, "Truncated Set Extended Color operands");

				operandStart = pos + 2;
				operandLength = dataLength;
				pos += 2 + dataLength;
				break;

			case 0x01:
				// Comment: fixed length byte 04.
				requireBytes(pos, 2, end, "Truncated Comment order");
				if (u8(data, pos + 1) != 0x04)
					throw error("Invalid Comment order length", pos + 1);

				operandStart = pos + 2;
				operandLength = 4;
				pos += 6;
				break;

			case 0x21:
				// Set Current Position: LEN=4, followed by X and Y.
				requireBytes(pos, 2, end, "Truncated Set Current Position order");

				if (u8(data, pos + 1) != 4)
					throw error("Invalid Set Current Position length", pos + 1);

				operandStart = pos + 2;
				operandLength = 4;
				pos += 6;
				break;

			case 0x33:
				// Set Character Cell:
				// 33 08 CELLX CELLY CELLXF CELLYF
				requireBytes(pos, 2, end, "Truncated Set Character Cell order");

				if (u8(data, pos + 1) != 8) {
					throw error("Invalid Set Character Cell length", pos + 1);
				}

				requireBytes(pos, 10, end, "Truncated Set Character Cell operands");

				operandStart = pos + 2;
				operandLength = 8;
				pos += 10;
				break;

			case 0x34:
			case 0x35:
				// Set Character Angle / Set Character Shear:
				// 34/35 04 X Y
				requireBytes(pos, 2, end, "Truncated Character Angle/Shear order");

				if (u8(data, pos + 1) != 4) {
					throw error("Invalid Character Angle/Shear length", pos + 1);
				}

				requireBytes(pos, 6, end, "Truncated Character Angle/Shear operands");

				operandStart = pos + 2;
				operandLength = 4;
				pos += 6;
				break;

			case 0x38:
			case 0x39:
			case 0x3A:
				// Set Character Set, Character Precision, Character Direction:
				// 38/39/3A 01 VALUE
				requireBytes(pos, 2, end, "Truncated Character Attribute order");

				if (u8(data, pos + 1) != 1) {
					throw error("Invalid Character Attribute order length", pos + 1);
				}

				requireBytes(pos, 3, end, "Truncated Character Attribute operands");

				operandStart = pos + 2;
				operandLength = 1;
				pos += 3;
				break;

			case 0x3E:
				System.out.printf("End Prologue: pos=%d end=%d remaining=%d%n", pos, end, end - pos);
				// End Prologue: reserved zero byte.
				requireBytes(pos, 2, end, "Truncated End Prologue order");

				if (u8(data, pos + 1) != 0)
					throw error("End Prologue reserved byte is nonzero", pos + 1);

				operandStart = pos + 1;
				operandLength = 1;
				pos += 2;
				break;


case 0x37:
    // Set Marker Cell: 37 04 WIDTH HEIGHT
    requireBytes(pos, 2, end, "Truncated Set Marker Cell order");

    if (u8(data, pos + 1) != 4) {
        throw error("Invalid Set Marker Cell length", pos + 1);
    }

    requireBytes(pos, 6, end, "Truncated Set Marker Cell operands");

    operandStart = pos + 2;
    operandLength = 4;
    pos += 6;
    break;

case 0x3B:
case 0x3C:
case 0x29:
    // Set Marker Precision, Set Marker Set, Set Marker Symbol.
    requireBytes(pos, 2, end, "Truncated Marker Attribute order");

    operandStart = pos + 1;
    operandLength = 1;
    pos += 2;
    break;

case 0xC2:
    // Marker at Given Position: C2 LEN X0 Y0 [X1 Y1 ...]
    requireBytes(pos, 2, end, "Truncated Marker-at-Given-Position order");

    int markerGivenLength = u8(data, pos + 1);

    if (markerGivenLength < 4 || (markerGivenLength % 4) != 0) {
        throw error("Invalid Marker-at-Given-Position length", pos + 1);
    }

    requireBytes(pos, 2 + markerGivenLength, end,
            "Marker-at-Given-Position exceeds segment boundary");

    operandStart = pos + 2;
    operandLength = markerGivenLength;
    pos += 2 + markerGivenLength;
    break;

case 0x82:
    // Marker at Current Position: 82 LEN [X1 Y1 ...]
    requireBytes(pos, 2, end, "Truncated Marker-at-Current-Position order");

    int markerCurrentLength = u8(data, pos + 1);

    if ((markerCurrentLength % 4) != 0) {
        throw error("Invalid Marker-at-Current-Position length", pos + 1);
    }

    requireBytes(pos, 2 + markerCurrentLength, end,
            "Marker-at-Current-Position exceeds segment boundary");

    operandStart = pos + 2;
    operandLength = markerCurrentLength;
    pos += 2 + markerCurrentLength;
    break;

			case 0x68:
				// Begin Area: 68 FLAGS
				requireBytes(pos, 2, end, "Truncated Begin Area order");

				int areaFlags = u8(data, pos + 1);

				// Bits 2-7 are reserved. Bit 0 is ignored by the 3179-G.
				if ((areaFlags & 0xFC) != 0) {
					throw error("Reserved Begin Area flag bits are nonzero", pos + 1);
				}

				operandStart = pos + 1;
				operandLength = 1;
				pos += 2;
				break;

			case 0x60:
				// End Area: 60 LEN DATA
				requireBytes(pos, 2, end, "Truncated End Area order");

				int endAreaLength = u8(data, pos + 1);

				requireBytes(pos, 2 + endAreaLength, end, "End Area order exceeds segment boundary");

				for (int i = 0; i < endAreaLength; i++) {
					if (u8(data, pos + 2 + i) != 0) {
						throw error("End Area data contains a nonzero byte", pos + 2 + i);
					}
				}

				operandStart = pos + 2;
				operandLength = endAreaLength;
				pos += 2 + endAreaLength;
				break;

			case 0x87:
				// Full Arc at Current Position:
				// 87 02 M
				requireBytes(pos, 2, end, "Truncated Full Arc-at-Current-Position order");

				int currentArcLength = u8(data, pos + 1);

				if (currentArcLength != 2) {
					throw error("Invalid Full Arc-at-Current-Position length", pos + 1);
				}

				requireBytes(pos, 2 + currentArcLength, end, "Full Arc-at-Current-Position exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = currentArcLength;
				pos += 2 + currentArcLength;
				break;

			case 0x85:
				// Fillet at Current Position:
				// 85 0C X1 Y1 X2 Y2 X3 Y3
				// Starting point comes from the current-position state.
				requireBytes(pos, 2, end, "Truncated Fillet-at-Current-Position order");

				int filletCurrentLength = u8(data, pos + 1);

				if (filletCurrentLength != 0x0C) {
					throw error("Invalid Fillet-at-Current-Position length", pos + 1);
				}

				requireBytes(pos, 2 + filletCurrentLength, end,
						"Fillet-at-Current-Position exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = filletCurrentLength;
				pos += 2 + filletCurrentLength;
				break;

			case 0xC5:
				// Fillet at Given Position:
				// C5 10 X0 Y0 X1 Y1 X2 Y2 X3 Y3
				requireBytes(pos, 2, end, "Truncated Fillet-at-Given-Position order");

				int filletGivenLength = u8(data, pos + 1);

				if (filletGivenLength != 0x10) {
					throw error("Invalid Fillet-at-Given-Position length", pos + 1);
				}

				requireBytes(pos, 2 + filletGivenLength, end,
						"Fillet-at-Given-Position exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = filletGivenLength;
				pos += 2 + filletGivenLength;
				break;

			case 0x81:
			case 0xC1:
				// Line at Current Position / Line at Given Position.
				requireBytes(pos, 2, end, "Truncated Line order");

				int lineLength = u8(data, pos + 1);

				if (code == 0x81) {
					if (lineLength < 4 || (lineLength % 4) != 0)
						throw error("Invalid Line-at-Current-Position length", pos + 1);
				} else {
					if (lineLength < 8 || ((lineLength - 4) % 4) != 0)
						throw error("Invalid Line order length", pos + 1);
				}

				requireBytes(pos, 2 + lineLength, end, "Line order exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = lineLength;
				pos += 2 + lineLength;
				break;

			case 0xC7:
				// Full Arc at Given Position:
				// C7 06 X0 Y0 M
				// Center X, center Y, and 8.8 multiplier.
				requireBytes(pos, 2, end, "Truncated Full Arc order");

				int fullArcLength = u8(data, pos + 1);

				if (fullArcLength != 6) {
					throw error("Invalid Full Arc length", pos + 1);
				}

				requireBytes(pos, 2 + fullArcLength, end, "Full Arc order exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = fullArcLength;
				pos += 2 + fullArcLength;
				break;

			case 0xD1: {
				// Begin Image at Given Position:
				// D1 0A X Y FORMAT WIDTH HEIGHT
				requireBytes(pos, 2, end, "Truncated Begin Image order");

				int imageOrderLength = u8(data, pos + 1);
				if (imageOrderLength != 0x0A && imageOrderLength != 0x0E) {
					throw error("Invalid Begin Image-at-Given-Position length", pos + 1);
				}

				requireBytes(pos, 2 + imageOrderLength, end, "Truncated Begin Image-at-Given-Position operands");

				operandStart = pos + 2;
				operandLength = imageOrderLength;
				pos += 2 + imageOrderLength;
				break;
			}

			case 0x91:
				// Begin Image at Current Position:
				// 91 06 FORMAT WIDTH HEIGHT
				// 91 0A FORMAT WIDTH HEIGHT IMAGEWIDTH IMAGEDEPTH
				requireBytes(pos, 2, end, "Truncated Begin Image-at-Current-Position order");

				int imageCurrentLength = u8(data, pos + 1);
				if (imageCurrentLength != 0x06 && imageCurrentLength != 0x0A) {
					throw error("Invalid Begin Image-at-Current-Position length", pos + 1);
				}

				requireBytes(pos, 2 + imageCurrentLength, end, "Truncated Begin Image-at-Current-Position operands");

				operandStart = pos + 2;
				operandLength = imageCurrentLength;
				pos += 2 + imageCurrentLength;
				break;

			case 0x92:
				// Image Data: 92 LEN DATA
				requireBytes(pos, 2, end, "Truncated Image Data order");

				int imageDataLength = u8(data, pos + 1);

				requireBytes(pos, 2 + imageDataLength, end, "Image Data exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = imageDataLength;
				pos += 2 + imageDataLength;
				break;

			case 0x93:
				// End Image: 93 LEN DATA
				requireBytes(pos, 2, end, "Truncated End Image order");

				int endImageLength = u8(data, pos + 1);

				requireBytes(pos, 2 + endImageLength, end, "End Image exceeds segment boundary");

				for (int i = 0; i < endImageLength; i++) {
					if (u8(data, pos + 2 + i) != 0) {
						throw error("End Image data contains a nonzero byte", pos + 2 + i);
					}
				}

				operandStart = pos + 2;
				operandLength = endImageLength;
				pos += 2 + endImageLength;
				break;

			case 0xC3:
				// Character String at Given Position:
				// C3 LEN X Y STRING...
				requireBytes(pos, 2, end, "Truncated Character String-at-Given-Position order");

				int characterGivenLength = u8(data, pos + 1);

				if (characterGivenLength < 4) {
					throw error("Invalid Character String-at-Given-Position length", pos + 1);
				}

				requireBytes(pos, 2 + characterGivenLength, end, "Character String exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = characterGivenLength;
				pos += 2 + characterGivenLength;
				break;

			case 0x83:
				// Character String at Current Position:
				// 83 LEN STRING...
				requireBytes(pos, 2, end, "Truncated Character String-at-Current-Position order");

				int characterCurrentLength = u8(data, pos + 1);

				requireBytes(pos, 2 + characterCurrentLength, end, "Character String exceeds segment boundary");

				if (characterCurrentLength < 1) {
					throw error("Invalid Character String-at-Current-Position length", pos + 1);
				}

				operandStart = pos + 2;
				operandLength = characterCurrentLength;
				pos += 2 + characterCurrentLength;
				break;

			case 0xE1:
				// Relative Line at Given Position:
				// E1 LEN X0 Y0 DX1 DY1 DX2 DY2 ...
				requireBytes(pos, 2, end, "Truncated Relative Line-at-Given-Position order");

				int relativeGivenLength = u8(data, pos + 1);

				// Four bytes for X0/Y0, plus at least one two-byte offset.
				if (relativeGivenLength < 6 || (relativeGivenLength % 2) != 0) {
					throw error("Invalid Relative Line-at-Given-Position length", pos + 1);
				}

				requireBytes(pos, 2 + relativeGivenLength, end,
						"Relative Line-at-Given-Position exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = relativeGivenLength;
				pos += 2 + relativeGivenLength;
				break;

			case 0xA1:
				// Relative Line at Current Position:
				// A1 LEN DX1 DY1 DX2 DY2 ...
				requireBytes(pos, 2, end, "Truncated Relative Line-at-Current-Position order");

				int relativeCurrentLength = u8(data, pos + 1);

				if (relativeCurrentLength < 2 || (relativeCurrentLength % 2) != 0) {
					throw error("Invalid Relative Line-at-Current-Position length", pos + 1);
				}

				requireBytes(pos, 2 + relativeCurrentLength, end,
						"Relative Line-at-Current-Position exceeds segment boundary");

				operandStart = pos + 2;
				operandLength = relativeCurrentLength;
				pos += 2 + relativeCurrentLength;
				break;

			default:
				throw error(String.format("Unsupported drawing order 0x%02X", code), pos);
			}

			if (pos > end)
				throw error("Drawing order exceeds segment boundary", orderStart);

			orders.add(new Order(code, copy(data, operandStart, operandLength), orderStart - start));
		}

		return orders;
	}

	private static void requireBytes(int pos, int count, int end, String message) {
		if (count < 0 || pos > end - count)
			throw error(message, pos);
	}

	private static void checkRange(byte[] data, int offset, int length) {
		if (offset < 0 || length < 0 || offset > data.length - length)
			throw new IllegalArgumentException("Invalid input range");
	}

	private static int u8(byte[] data, int pos) {
		return data[pos] & 0xFF;
	}

	private static int u16(byte[] data, int pos) {
		return (u8(data, pos) << 8) | u8(data, pos + 1);
	}

	private static byte[] copy(byte[] data, int offset, int length) {
		byte[] result = new byte[length];
		System.arraycopy(data, offset, result, 0, length);
		return result;
	}

	private static IllegalArgumentException error(String message, int offset) {
		return new IllegalArgumentException(message + " at byte offset " + offset);
	}

	public static final class Picture {
		private final int partitionId;
		private final int spanningFlag;
		private final int interpretationMode;
		private final List<Segment> segments;

		private Picture(int partitionId, int spanningFlag, int interpretationMode, List<Segment> segments) {
			this.partitionId = partitionId;
			this.spanningFlag = spanningFlag;
			this.interpretationMode = interpretationMode;
			this.segments = Collections.unmodifiableList(new ArrayList<>(segments));
		}

		public int getPartitionId() {
			return partitionId;
		}

		public int getSpanningFlag() {
			return spanningFlag;
		}

		public int getInterpretationMode() {
			return interpretationMode;
		}

		public List<Segment> getSegments() {
			return segments;
		}
	}

	public static final class Segment {
		private final byte[] name;
		private final int flags1;
		private final int flags2;
		private final int segmentLength;
		private final byte[] predecessorSuccessor;
		private final List<Order> orders;
		private final int nextOffset;

		private Segment(byte[] name, int flags1, int flags2, int segmentLength, byte[] predecessorSuccessor,
				List<Order> orders, int nextOffset) {
			this.name = name.clone();
			this.flags1 = flags1;
			this.flags2 = flags2;
			this.segmentLength = segmentLength;
			this.predecessorSuccessor = predecessorSuccessor.clone();
			this.orders = Collections.unmodifiableList(new ArrayList<>(orders));
			this.nextOffset = nextOffset;
		}

		public byte[] getName() {
			return name.clone();
		}

		public int getFlags1() {
			return flags1;
		}

		public int getFlags2() {
			return flags2;
		}

		public int getSegmentLength() {
			return segmentLength;
		}

		public byte[] getPredecessorSuccessor() {
			return predecessorSuccessor.clone();
		}

		public List<Order> getOrders() {
			return orders;
		}

		public boolean isInvisible() {
			return (flags1 & 0x01) != 0;
		}

		public boolean isHighlighted() {
			return (flags1 & 0x10) != 0;
		}

		public boolean isChained() {
			return (flags2 & 0x01) == 0;
		}

		public boolean hasPrologue() {
			return (flags2 & 0x08) != 0;
		}

		public int getAppendMode() {
			return (flags2 >>> 5) & 0x03;
		}

		public boolean hasNoSegmentData() {
			return (flags2 & 0x80) != 0;
		}
	}

	public static final class Order {
		private final int code;
		private final byte[] operands;
		private final int segmentOffset;

		private Order(int code, byte[] operands, int segmentOffset) {
			this.code = code;
			this.operands = operands.clone();
			this.segmentOffset = segmentOffset;
		}

		public int getCode() {
			return code;
		}

		public byte[] getOperands() {
			return operands.clone();
		}

		public int getSegmentOffset() {
			return segmentOffset;
		}

		/**
		 * Read an unsigned 16-bit coordinate operand. The caller supplies the byte
		 * offset within the operand array.
		 */
		public int getUnsignedCoordinate(int operandOffset) {
			if (operandOffset < 0 || operandOffset + 1 >= operands.length)
				throw new IndexOutOfBoundsException("Coordinate operand");
			return ((operands[operandOffset] & 0xFF) << 8) | (operands[operandOffset + 1] & 0xFF);
		}
	}
}
