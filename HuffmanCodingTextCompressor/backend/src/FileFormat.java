import exceptions.CompressionException;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Describes the .hctc compressed file format (all members are static constants/helpers).
 *
 *   4 bytes  "HCTC"          magic number (identifies our file type)
 *   1 byte   version         (1)
 *   varint   totalChars      number of characters in the original text
 *   varint   distinct        number of different characters (N)
 *   N times: varint codePoint, varint frequency      <- the Huffman METADATA
 *   1 byte   padBits         unused bits in the last data byte
 *   rest     data bytes      the Huffman-encoded bits
 *
 * A "varint" stores small numbers in fewer bytes (7 bits per byte) to keep the header small.
 */
public final class FileFormat {
    public static final byte[] MAGIC = {'H', 'C', 'T', 'C'};
    public static final int VERSION = 1;

    private FileFormat() { }   // utility class: no objects

    public static void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & ~0x7F) != 0) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    public static int readVarInt(DataInputStream in) throws IOException {
        int result = 0, shift = 0;
        while (true) {
            int b = in.readUnsignedByte();
            result |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return result;
            shift += 7;
            if (shift > 28) throw new CompressionException("Corrupted file: invalid number encoding.");
        }
    }
}
