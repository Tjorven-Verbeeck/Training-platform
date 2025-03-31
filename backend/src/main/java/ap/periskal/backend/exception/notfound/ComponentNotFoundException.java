package ap.periskal.backend.exception.notfound;

public class ComponentNotFoundException extends NotFoundException {
    private static final long serialVersionUID = 1L;

    public ComponentNotFoundException(String message) {
        super(message);
    }
}
