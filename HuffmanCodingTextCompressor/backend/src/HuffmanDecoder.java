import exceptions.CompressionException;

/** Turns a stream of bits back into text by walking the Huffman tree. */
public class HuffmanDecoder {

    /**
     * Start at the root. Bit 0 -> go left, bit 1 -> go right.
     * When a leaf is reached, output its character and go back to the root.
     */
    public String decode(byte[] data, int padBits, HuffmanTree tree, int totalChars) {
        if (padBits < 0 || padBits > 7) {
            throw new CompressionException("Corrupted file: invalid padding value.");
        }
        long totalBits = data.length * 8L - padBits;
        StringBuilder out = new StringBuilder(totalChars);
        HuffmanNode root = tree.getRoot();

        if (root.isLeaf()) {   // only one distinct character: every character used one '0' bit
            if (totalBits < totalChars) throw new CompressionException("Corrupted file: data is too short.");
            int cp = ((LeafNode) root).getCharacter();
            for (int i = 0; i < totalChars; i++) out.appendCodePoint(cp);
            return out.toString();
        }

        HuffmanNode current = root;
        int decoded = 0;
        for (long i = 0; i < totalBits && decoded < totalChars; i++) {
            int bit = (data[(int) (i >> 3)] >> (7 - (int) (i & 7))) & 1;
            InternalNode node = (InternalNode) current;
            current = (bit == 0) ? node.getLeft() : node.getRight();
            if (current.isLeaf()) {
                out.appendCodePoint(((LeafNode) current).getCharacter());
                decoded++;
                current = root;
            }
        }
        if (decoded < totalChars) {
            throw new CompressionException("Corrupted file: the data ended before all characters were decoded.");
        }
        return out.toString();
    }
}
