package exceptions;

/**
 * CHECKED custom exception (extends Exception).
 * Thrown when the USER'S input is not acceptable (empty text, too large, not a compressed file...).
 * Because it is checked, the compiler forces callers to either catch it or declare "throws".
 */
public class InvalidTextException extends Exception {
    public InvalidTextException(String message) {
        super(message); // super() passes the message to the parent class
    }
}
