package ap.periskal.backend.exception.io;

public class DirectoryCreationException extends IOException {
    private static final long serialVersionUID = 1L;

    public DirectoryCreationException(String message) {
        super(message);
    }
}
