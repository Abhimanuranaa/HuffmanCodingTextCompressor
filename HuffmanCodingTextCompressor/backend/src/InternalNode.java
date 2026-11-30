/**
 * An internal (parent) node has no character. It only joins two child nodes and
 * stores the SUM of their frequencies. Left edge = 0, right edge = 1.
 */
public class InternalNode extends HuffmanNode {

    private final HuffmanNode left;
    private final HuffmanNode right;

    public InternalNode(HuffmanNode left, HuffmanNode right) {
        super(left.getFrequency() + right.getFrequency(),
              Math.min(left.getMinChar(), right.getMinChar()));
        this.left = left;
        this.right = right;
    }

    public HuffmanNode getLeft()  { return left; }
    public HuffmanNode getRight() { return right; }

    @Override
    public boolean isLeaf() { return false; }

    @Override
    public String describe() { return "Internal[" + frequency + "]"; }
}
