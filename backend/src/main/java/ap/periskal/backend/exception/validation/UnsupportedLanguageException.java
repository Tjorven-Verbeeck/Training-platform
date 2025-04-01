package ap.periskal.backend.exception.validation;

public class UnsupportedLanguageException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public UnsupportedLanguageException(String message) {
        super(message);
    }
}
