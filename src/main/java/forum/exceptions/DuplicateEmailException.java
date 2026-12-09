package forum.exceptions;

/**
 * DuplicateEmailException
 */
public class DuplicateEmailException  extends RuntimeException{
    public DuplicateEmailException(String message) {
        super(message);
    }
}
