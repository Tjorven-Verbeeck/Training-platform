package ap.periskal.backend.exception.validation.media;

import ap.periskal.backend.exception.validation.ValidationException;

public class MediaUploadConflictException extends ValidationException {
    private static final long serialVersionUID = 1L;
    
    public MediaUploadConflictException(String message) {
        super(message);
    }
}
