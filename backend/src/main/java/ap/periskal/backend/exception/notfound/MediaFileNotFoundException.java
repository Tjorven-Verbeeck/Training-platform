package ap.periskal.backend.exception.notfound;

public class MediaFileNotFoundException extends NotFoundException {
    private static final long serialVersionUID = 1L;

    public MediaFileNotFoundException(String message) {
        super(message);
    }
}
