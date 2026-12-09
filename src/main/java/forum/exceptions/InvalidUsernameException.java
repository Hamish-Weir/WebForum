package forum.exceptions;

/**
 * InvalidUsernameException
 */
public class InvalidUsernameException extends RuntimeException{
    public InvalidUsernameException(String message) {
        super(message);
    }
}
