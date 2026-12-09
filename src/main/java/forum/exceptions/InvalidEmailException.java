package forum.exceptions;

/**
 * InvalidEmailException
 */
public class InvalidEmailException extends RuntimeException {
    public InvalidEmailException(String message) {
        super(message);
    }
}
