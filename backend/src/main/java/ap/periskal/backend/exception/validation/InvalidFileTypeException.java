package ap.periskal.backend.exception.validation;

public class InvalidFileTypeException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public InvalidFileTypeException(String message) {
        super(message);
    }
}
