package ap.periskal.backend.exception.validation.training;

import ap.periskal.backend.exception.validation.ValidationException;

public class InvalidTrainingDataException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public InvalidTrainingDataException(String message) {
        super(message);
    }
}
