import exceptions.CompressionException;

import java.util.*;

/**
 * Builds the Huffman tree from a frequency map and generates the binary codes.
 *
 * Steps (this is the heart of the algorithm):
 *  1. Make one LeafNode per character and put all of them in a PriorityQueue (min-heap).
 *  2. Repeatedly remove the TWO lowest-frequency nodes, join them under a new InternalNode
 *     (first = left/0, second = right/1) and put the new node back.
 *  3. When only one node is left, it is the root.
 *  4. Walk the tree: going left appends '0', going right appends '1' -> code of each leaf.
 */
public class HuffmanTree {

    private final HuffmanNode root;
    private final Map<Integer, Integer> frequencies;
    // TreeMap keeps the codes SORTED by character
    private final Map<Integer, String> codes = new TreeMap<>();

    public HuffmanTree(Map<Integer, Integer> frequencies) {
        if (frequencies == null || frequencies.isEmpty()) {
            throw new CompressionException("Cannot build a Huffman tree without characters.");
        }
        this.frequencies = frequencies;
        this.root = buildTree(frequencies);
        generateCodes(root, "");
    }

    private HuffmanNode buildTree(Map<Integer, Integer> freq) {
        PriorityQueue<HuffmanNode> queue = new PriorityQueue<>();   // uses compareTo of HuffmanNode
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            queue.add(new LeafNode(e.getKey(), e.getValue()));      // auto-unboxing Integer -> int
        }
        while (queue.size() > 1) {
            HuffmanNode first = queue.poll();    // smallest
            HuffmanNode second = queue.poll();   // second smallest
            queue.add(new InternalNode(first, second));
        }
        return queue.poll();
    }

    /**
     * Recursive code generation.
     * NOTE (String immutability): prefix + "0" does not change prefix, it creates a NEW String.
     */
    private void generateCodes(HuffmanNode node, String prefix) {
        if (node.isLeaf()) {   // polymorphism: the right isLeaf() runs for each node type
            int ch = ((LeafNode) node).getCharacter();
            // Special case: text with ONE distinct character -> give it the code "0"
            codes.put(ch, prefix.isEmpty() ? "0" : prefix);
        } else {
            InternalNode in = (InternalNode) node;
            generateCodes(in.getLeft(), prefix + "0");
            generateCodes(in.getRight(), prefix + "1");
        }
    }

    public HuffmanNode getRoot() { return root; }
    public Map<Integer, Integer> getFrequencies() { return Collections.unmodifiableMap(frequencies); }
    public Map<Integer, String> getCodes() { return Collections.unmodifiableMap(codes); }

    /** Breadth-first walk with a Queue (LinkedList). Returns {leaves, internalNodes, height}. */
    public int[] nodeStats() {
        Queue<HuffmanNode> queue = new LinkedList<>();
        queue.add(root);
        int leaves = 0, internals = 0, height = 0;
        while (!queue.isEmpty()) {
            int levelSize = queue.size();
            for (int i = 0; i < levelSize; i++) {
                HuffmanNode n = queue.remove();
                if (n.isLeaf()) {
                    leaves++;
                } else {
                    internals++;
                    queue.add(((InternalNode) n).getLeft());
                    queue.add(((InternalNode) n).getRight());
                }
            }
            height++;
        }
        return new int[]{leaves, internals, Math.max(0, height - 1)};
    }

    /** The tree as JSON text, used by the Visualizer page. */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        nodeToJson(root, sb);
        return sb.toString();
    }

    private void nodeToJson(HuffmanNode n, StringBuilder sb) {
        if (n.isLeaf()) {
            int ch = ((LeafNode) n).getCharacter();
            sb.append("{\"leaf\":true,\"ch\":").append(JsonUtil.quote(displayChar(ch)))
              .append(",\"freq\":").append(n.getFrequency())
              .append(",\"code\":").append(JsonUtil.quote(codes.get(ch))).append('}');
        } else {
            InternalNode in = (InternalNode) n;
            sb.append("{\"leaf\":false,\"freq\":").append(n.getFrequency()).append(",\"left\":");
            nodeToJson(in.getLeft(), sb);
            sb.append(",\"right\":");
            nodeToJson(in.getRight(), sb);
            sb.append('}');
        }
    }

    /** Static helper: readable name for invisible characters. */
    public static String displayChar(int cp) {
        switch (cp) {
            case ' ':  return "SPACE";
            case '\n': return "\\n";
            case '\r': return "\\r";
            case '\t': return "\\t";
            default:
                if (Character.isISOControl(cp)) return String.format("U+%04X", cp);
                return new String(Character.toChars(cp));
        }
    }
}
