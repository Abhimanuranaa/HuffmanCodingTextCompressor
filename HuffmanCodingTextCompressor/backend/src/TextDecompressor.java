import exceptions.CompressionException;
import exceptions.InvalidTextException;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

/**
 * Reads a .hctc file, rebuilds the SAME Huffman tree from the stored frequencies
 * and decodes the data. Needs nothing except the file itself.
 */
public class TextDecompressor {

    public DecompressionResult decompress(byte[] file) throws InvalidTextException {
        long start = System.nanoTime();
        if (file == null || file.length == 0) {
            throw new InvalidTextException("The uploaded file is empty.");
        }
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(file))) {
            // 1. check magic number + version
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (!Arrays.equals(magic, FileFormat.MAGIC)) {
                throw new CompressionException("This is not a Huffman .hctc file (wrong header).");
            }
            int version = in.readUnsignedByte();
            if (version != FileFormat.VERSION) {
                throw new CompressionException("Unsupported file version: " + version);
            }
            // 2. read metadata
            int totalChars = FileFormat.readVarInt(in);
            int distinct = FileFormat.readVarInt(in);
            if (totalChars <= 0 || distinct <= 0 || distinct > totalChars) {
                throw new CompressionException("Corrupted file: invalid metadata.");
            }
            Map<Integer, Integer> freq = new TreeMap<>();
            long sum = 0;
            for (int i = 0; i < distinct; i++) {
                int cp = FileFormat.readVarInt(in);
                int f = FileFormat.readVarInt(in);
                if (!Character.isValidCodePoint(cp) || f <= 0) {
                    throw new CompressionException("Corrupted file: invalid frequency table.");
                }
                freq.put(cp, f);
                sum += f;
            }
            if (sum != totalChars || freq.size() != distinct) {
                throw new CompressionException("Corrupted file: frequency table does not match.");
            }
            int padBits = in.readUnsignedByte();
            byte[] data = new byte[in.available()];
            in.readFully(data);
            // 3. rebuild the tree and decode
            HuffmanTree tree = new HuffmanTree(freq);
            String text = new HuffmanDecoder().decode(data, padBits, tree, totalChars);
            long millis = (System.nanoTime() - start) / 1_000_000;
            return new DecompressionResult(text, file.length,
                    text.getBytes(StandardCharsets.UTF_8).length, totalChars, distinct, millis);
        } catch (EOFException e) {                                   // file ended too early
            throw new CompressionException("Corrupted file: it ends unexpectedly.", e);
        } catch (IOException e) {
            throw new CompressionException("Could not read the file.", e);
        }
    }
}
