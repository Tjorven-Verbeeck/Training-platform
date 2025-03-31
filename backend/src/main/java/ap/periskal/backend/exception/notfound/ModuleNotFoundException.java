package ap.periskal.backend.exception.notfound;

public class ModuleNotFoundException extends NotFoundException {
    private static final long serialVersionUID = 2L;

    public ModuleNotFoundException(String message) {
        super(message);
    }
}
