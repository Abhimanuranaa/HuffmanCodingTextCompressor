import exceptions.CompressionException;

import java.util.HashMap;
import java.util.Map;

/** Turns text into a packed stream of bits using the Huffman codes. */
public class HuffmanEncoder {

    public static final int PREVIEW_BITS = 4096;   // static constant

    /** Step 1 of the algorithm: count every character in a HashMap. Static: needs no object. */
    public static Map<Integer, Integer> countFrequencies(String text) {
        Map<Integer, Integer> freq = new HashMap<>();
        int[] codePoints = text.codePoints().toArray();   // handles emojis (2 chars = 1 code point)
        for (int cp : codePoints) {
            Integer old = freq.get(cp);                    // Wrapper class Integer (may be null)
            freq.put(cp, old == null ? 1 : old + 1);       // autoboxing int -> Integer
        }
        return freq;
    }

    // METHOD OVERLOADING: same name, different parameters
    public EncodedData encode(String text, HuffmanTree tree) {
        return encode(text, tree.getCodes());
    }

    public EncodedData encode(String text, Map<Integer, String> codes) {
        StringBuilder bits = new StringBuilder();          // StringBuilder: fast, mutable
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            String code = codes.get(cp);
            if (code == null) {
                throw new CompressionException("No Huffman code for character U+" + Integer.toHexString(cp));
            }
            bits.append(code);
            i += Character.charCount(cp);
        }
        int totalBits = bits.length();
        byte[] packed = new byte[(totalBits + 7) / 8];
        for (int b = 0; b < totalBits; b++) {              // pack 8 bits into each byte
            if (bits.charAt(b) == '1') {
                packed[b >> 3] |= (byte) (1 << (7 - (b & 7)));
            }
        }
        int pad = (8 - totalBits % 8) % 8;
        String preview = bits.substring(0, Math.min(totalBits, PREVIEW_BITS));
        return new EncodedData(packed, pad, totalBits, preview);
    }
}
