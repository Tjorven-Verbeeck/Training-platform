package ap.periskal.backend.exception.io;

public class FileReadException extends IOException {
    private static final long serialVersionUID = 1L;

    public FileReadException(String message) {
        super(message);
    }
}
