import exceptions.CompressionException;
import exceptions.InvalidTextException;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Coordinates the whole COMPRESSION pipeline. Implements the Compressor interface.
 * count frequencies -> build tree -> generate codes -> encode bits -> write .hctc file.
 */
public class TextCompressor implements Compressor {

    public static final int MAX_CHARS = 8_000_000;       // static constant: input limit

    // METHOD OVERLOADING: convenience version with a default file name
    public CompressionResult compress(String text) throws InvalidTextException {
        return compress(text, "pasted-text.txt");
    }

    @Override
    public CompressionResult compress(String text, String fileName) throws InvalidTextException {
        long start = System.nanoTime();
        validate(text);                                         // INPUT VALIDATION (may throw)

        Map<Integer, Integer> freq = HuffmanEncoder.countFrequencies(text);   // HashMap
        HuffmanTree tree = new HuffmanTree(freq);                              // PriorityQueue inside
        EncodedData encoded = new HuffmanEncoder().encode(text, tree);

        // ---- build the .hctc file: header (metadata) + data
        byte[] file;
        int headerSize;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bos)) {   // try-with-resources closes automatically
            out.write(FileFormat.MAGIC);
            out.writeByte(FileFormat.VERSION);
            FileFormat.writeVarInt(out, text.codePointCount(0, text.length()));
            FileFormat.writeVarInt(out, freq.size());
            for (Map.Entry<Integer, Integer> e : new TreeMap<>(freq).entrySet()) {   // sorted metadata
                FileFormat.writeVarInt(out, e.getKey());
                FileFormat.writeVarInt(out, e.getValue());
            }
            out.writeByte(encoded.getPadBits());
            out.flush();
            headerSize = bos.size();
            out.write(encoded.getBytes());
        } catch (IOException e) {
            throw new CompressionException("Could not create the compressed file.", e);
        }
        file = bos.toByteArray();

        // ---- statistics for the UI
        Set<Integer> unique = new HashSet<>(freq.keySet());                 // HashSet: unique characters
        Set<Integer> sorted = new TreeSet<>(freq.keySet());                 // TreeSet: sorted unique
        Set<Integer> firstSeen = new LinkedHashSet<>();                     // LinkedHashSet: first-appearance order
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            firstSeen.add(cp);
            i += Character.charCount(cp);
        }

        long originalSize = text.getBytes(StandardCharsets.UTF_8).length;
        long millis = (System.nanoTime() - start) / 1_000_000;
        int totalChars = text.codePointCount(0, text.length());

        return new CompressionResult(fileName, totalChars, unique.size(), originalSize, file.length,
                headerSize, encoded.getTotalBits(), encoded.getPreview(), joinChars(sorted, 200),
                joinChars(firstSeen, 200), tree.toJson(), tree.nodeStats(),
                buildTable(freq, tree, totalChars), file, millis);
    }

    /** Throws the CHECKED InvalidTextException for bad input. "throws" declares it. */
    public static void validate(String text) throws InvalidTextException {
        if (text == null || text.isEmpty()) {
            throw new InvalidTextException("Input is empty. Please enter or upload some text first.");
        }
        if (text.length() > MAX_CHARS) {
            throw new InvalidTextException("Text is too large (limit is " + MAX_CHARS + " characters).");
        }
    }

    /** 2-D array: each row = {character, code point, frequency, percent, code, code length}. */
    private String[][] buildTable(Map<Integer, Integer> freq, HuffmanTree tree, int totalChars) {
        List<Map.Entry<Integer, Integer>> entries = new ArrayList<>(freq.entrySet());
        // Comparator: higher frequency first, then smaller character first
        Collections.sort(entries, new Comparator<Map.Entry<Integer, Integer>>() {
            @Override
            public int compare(Map.Entry<Integer, Integer> a, Map.Entry<Integer, Integer> b) {
                int byFreq = b.getValue().compareTo(a.getValue());      // Wrapper class compareTo
                return byFreq != 0 ? byFreq : a.getKey().compareTo(b.getKey());
            }
        });
        String[][] table = new String[entries.size()][6];
        int row = 0;
        Iterator<Map.Entry<Integer, Integer>> it = entries.iterator();  // Iterator traversal
        while (it.hasNext()) {
            Map.Entry<Integer, Integer> e = it.next();
            String code = tree.getCodes().get(e.getKey());
            table[row][0] = HuffmanTree.displayChar(e.getKey());
            table[row][1] = String.format("U+%04X", e.getKey());
            table[row][2] = String.valueOf(e.getValue());
            table[row][3] = String.format("%.2f", e.getValue() * 100.0 / totalChars);
            table[row][4] = code;
            table[row][5] = String.valueOf(code.length());
            row++;
        }
        return table;
    }

    private String joinChars(Set<Integer> chars, int limit) {
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (Integer cp : chars) {
            if (n++ == limit) { sb.append(" ..."); break; }
            if (sb.length() > 0) sb.append(' ');
            sb.append(HuffmanTree.displayChar(cp));
        }
        return sb.toString();
    }

    /** Static utility: 1536 -> "1.50 KB" (used in log messages). */
    public static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }
}
