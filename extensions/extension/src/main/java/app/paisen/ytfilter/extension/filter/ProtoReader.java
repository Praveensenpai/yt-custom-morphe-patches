package app.paisen.ytfilter.extension.filter;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Lightweight, allocation-minimal protobuf wire format reader and field filter.
 */
public final class ProtoReader {

    public static final int WIRE_VARINT = 0;
    public static final int WIRE_FIXED64 = 1;
    public static final int WIRE_LENGTH_DELIMITED = 2;
    public static final int WIRE_FIXED32 = 5;

    private ProtoReader() {
    }

    public interface FieldVisitor {
        /**
         * @return true to continue scanning, false to stop early.
         */
        boolean onField(int fieldNumber, int wireType, int valueStart, int valueEnd);
    }

    public interface EntryDropPredicate {
        boolean shouldDrop(int fieldNumber, byte[] bytes, int payloadStart, int payloadEnd);
    }

    public static void visit(byte[] bytes, int start, int end, FieldVisitor visitor) {
        if (bytes == null || start < 0 || end > bytes.length || start >= end) {
            return;
        }
        int pos = start;
        while (pos < end) {
            long tagRes = readVarint(bytes, pos, end);
            if (tagRes < 0) {
                return;
            }
            int tag = (int) tagRes;
            pos = (int) (tagRes >>> 32);
            int fieldNumber = tag >>> 3;
            int wireType = tag & 0x7;
            if (fieldNumber <= 0) {
                return;
            }

            int valueStart = pos;
            int valueEnd;
            switch (wireType) {
                case WIRE_VARINT: {
                    long valRes = readVarint(bytes, pos, end);
                    if (valRes < 0) {
                        return;
                    }
                    valueEnd = (int) (valRes >>> 32);
                    break;
                }
                case WIRE_FIXED64:
                    valueEnd = pos + 8;
                    if (valueEnd > end) {
                        return;
                    }
                    break;
                case WIRE_FIXED32:
                    valueEnd = pos + 4;
                    if (valueEnd > end) {
                        return;
                    }
                    break;
                case WIRE_LENGTH_DELIMITED: {
                    long lenRes = readVarint(bytes, pos, end);
                    if (lenRes < 0) {
                        return;
                    }
                    int len = (int) lenRes;
                    valueStart = (int) (lenRes >>> 32);
                    if (len < 0 || valueStart + len > end) {
                        return;
                    }
                    valueEnd = valueStart + len;
                    break;
                }
                default:
                    return;
            }

            pos = valueEnd;
            if (!visitor.onField(fieldNumber, wireType, valueStart, valueEnd)) {
                return;
            }
        }
    }

    public static String readString(byte[] bytes, int start, int end) {
        if (bytes == null || start < 0 || end > bytes.length || start >= end) {
            return "";
        }
        return new String(bytes, start, end - start, StandardCharsets.UTF_8);
    }

    /**
     * Walks nested length-delimited field path and visits all matches at the leaf.
     */
    public static void visitPath(
            byte[] bytes,
            int start,
            int end,
            int[] path,
            int depth,
            FieldVisitor leafVisitor
    ) {
        if (depth >= path.length) {
            return;
        }
        int targetField = path[depth];
        visit(bytes, start, end, (fieldNumber, wireType, valueStart, valueEnd) -> {
            if (fieldNumber != targetField || wireType != WIRE_LENGTH_DELIMITED) {
                return true;
            }
            if (depth == path.length - 1) {
                return leafVisitor.onField(fieldNumber, wireType, valueStart, valueEnd);
            }
            visitPath(bytes, valueStart, valueEnd, path, depth + 1, leafVisitor);
            return true;
        });
    }

    /**
     * Rewrites top-level message bytes dropping any length-delimited fields matching predicate.
     * Returns null if nothing was dropped.
     */
    public static byte[] dropTopLevelFields(byte[] bytes, EntryDropPredicate predicate) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        ByteArrayOutputStream kept = null;
        int lastCopyEnd = 0;
        int pos = 0;
        int end = bytes.length;

        while (pos < end) {
            int fieldStart = pos;
            long tagRes = readVarint(bytes, pos, end);
            if (tagRes < 0) {
                return null;
            }
            int tag = (int) tagRes;
            pos = (int) (tagRes >>> 32);
            int fieldNumber = tag >>> 3;
            int wireType = tag & 0x7;
            if (fieldNumber <= 0) {
                return null;
            }

            int valueStart = pos;
            int valueEnd;
            switch (wireType) {
                case WIRE_VARINT: {
                    long valRes = readVarint(bytes, pos, end);
                    if (valRes < 0) {
                        return null;
                    }
                    valueEnd = (int) (valRes >>> 32);
                    break;
                }
                case WIRE_FIXED64:
                    valueEnd = pos + 8;
                    if (valueEnd > end) {
                        return null;
                    }
                    break;
                case WIRE_FIXED32:
                    valueEnd = pos + 4;
                    if (valueEnd > end) {
                        return null;
                    }
                    break;
                case WIRE_LENGTH_DELIMITED: {
                    long lenRes = readVarint(bytes, pos, end);
                    if (lenRes < 0) {
                        return null;
                    }
                    int len = (int) lenRes;
                    valueStart = (int) (lenRes >>> 32);
                    if (len < 0 || valueStart + len > end) {
                        return null;
                    }
                    valueEnd = valueStart + len;
                    break;
                }
                default:
                    return null;
            }

            pos = valueEnd;
            if (wireType == WIRE_LENGTH_DELIMITED
                    && predicate.shouldDrop(fieldNumber, bytes, valueStart, valueEnd)) {
                if (kept == null) {
                    kept = new ByteArrayOutputStream(bytes.length);
                }
                if (fieldStart > lastCopyEnd) {
                    kept.write(bytes, lastCopyEnd, fieldStart - lastCopyEnd);
                }
                lastCopyEnd = valueEnd;
            }
        }

        if (kept == null) {
            return null;
        }
        if (lastCopyEnd < end) {
            kept.write(bytes, lastCopyEnd, end - lastCopyEnd);
        }
        return kept.toByteArray();
    }

    /**
     * Reads up to 32-bit positive varint/tag; packs next position in upper 32 bits.
     * Returns -1 on malformed/truncated varint.
     */
    private static long readVarint(byte[] bytes, int pos, int end) {
        int result = 0;
        int shift = 0;
        while (pos < end && shift < 64) {
            byte b = bytes[pos++];
            if (shift < 32) {
                result |= (b & 0x7F) << shift;
            }
            if ((b & 0x80) == 0) {
                return (((long) pos) << 32) | (result & 0xFFFFFFFFL);
            }
            shift += 7;
        }
        return -1L;
    }
}
