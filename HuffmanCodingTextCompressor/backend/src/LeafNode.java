/**
 * A leaf holds ONE real character. Inherits from HuffmanNode.
 * We store the character as an int "code point" so emojis and other Unicode text work too.
 */
public class LeafNode extends HuffmanNode {

    private final int character;

    public LeafNode(int character, int frequency) {
        super(frequency, character);   // call the parent constructor
        this.character = character;
    }

    // Overloaded constructor that chains to the one above using this(...)
    public LeafNode(char character, int frequency) {
        this((int) character, frequency);
    }

    public int getCharacter() { return character; }

    @Override  // Method overriding: gives the abstract method a real body
    public boolean isLeaf() { return true; }

    @Override
    public String describe() {
        return "Leaf[" + HuffmanTree.displayChar(character) + ":" + frequency + "]";
    }
}
