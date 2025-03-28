package ap.periskal.backend.exception.validation;

public class InvalidModuleDataException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public InvalidModuleDataException(String message) {
        super(message);
    }
}
