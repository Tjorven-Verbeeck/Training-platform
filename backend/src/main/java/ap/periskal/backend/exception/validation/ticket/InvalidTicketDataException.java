package ap.periskal.backend.exception.validation.ticket;

import ap.periskal.backend.exception.validation.ValidationException;

public class InvalidTicketDataException extends ValidationException {
    private static final long serialVersionUID = 1L;

    public InvalidTicketDataException(String message) {
        super(message);
    }
}
