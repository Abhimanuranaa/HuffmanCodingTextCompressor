package exceptions;

/**
 * UNCHECKED custom exception (extends RuntimeException).
 * Thrown when something goes wrong INSIDE the algorithm or file format
 * (corrupted compressed file, wrong magic number, missing Huffman code...).
 * Unchecked exceptions do not need "throws"; they propagate up the call stack automatically.
 */
public class CompressionException extends RuntimeException {
    public CompressionException(String message) {
        super(message);
    }

    // Overloaded constructor: wraps a lower-level exception (exception chaining)
    public CompressionException(String message, Throwable cause) {
        super(message, cause);
    }
}
