package ap.periskal.backend.exception.validation.exam;

import ap.periskal.backend.exception.validation.ValidationException;

public class NoAttemptsLeftException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public NoAttemptsLeftException(String message) {
        super(message);
    }
}
