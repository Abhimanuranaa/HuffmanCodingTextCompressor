/**
 * ABSTRACT BASE CLASS for every node in the Huffman tree.
 *  - Abstraction : cannot be instantiated, only LeafNode / InternalNode can.
 *  - Inheritance : LeafNode and InternalNode extend this class.
 *  - Comparable  : lets PriorityQueue order nodes (lowest frequency first).
 *
 * Tie-break rule: if two nodes have the same frequency, the node containing the
 * smaller character wins. This makes the tree DETERMINISTIC, so the decompressor can
 * rebuild exactly the same tree from the stored frequencies.
 */
public abstract class HuffmanNode implements Comparable<HuffmanNode> {

    protected final int frequency;   // how many times the character(s) below this node occur
    protected final int minChar;     // smallest character (code point) in this subtree (for tie-break)

    protected HuffmanNode(int frequency, int minChar) {
        this.frequency = frequency;  // 'this' separates the field from the parameter
        this.minChar = minChar;
    }

    public int getFrequency() { return frequency; }
    public int getMinChar()   { return minChar; }

    // Abstract methods: every subclass MUST override them (polymorphism)
    public abstract boolean isLeaf();
    public abstract String describe();

    @Override
    public int compareTo(HuffmanNode other) {
        int byFrequency = Integer.compare(this.frequency, other.frequency);
        return (byFrequency != 0) ? byFrequency : Integer.compare(this.minChar, other.minChar);
    }

    @Override
    public String toString() { return describe(); }
}
