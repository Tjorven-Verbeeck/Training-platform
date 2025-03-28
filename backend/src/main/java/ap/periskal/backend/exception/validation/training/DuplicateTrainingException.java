package ap.periskal.backend.exception.validation.training;

import ap.periskal.backend.exception.validation.ValidationException;

public class DuplicateTrainingException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public DuplicateTrainingException(String message) {
        super(message);
    }
}
