import exceptions.InvalidTextException;

/**
 * INTERFACE: a contract. Any class that "implements Compressor" must provide compress().
 * TextCompressor implements it. Code can depend on the interface, not the concrete class.
 */
public interface Compressor {

    CompressionResult compress(String text, String fileName) throws InvalidTextException;

    // default method (Java 8+): has a body, implementing classes may reuse or override it
    default String getAlgorithmName() { return "Huffman Coding"; }
}
