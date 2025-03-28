package ap.periskal.backend.exception.authentication;

public class MissingTokenException extends AuthenticationException {
    public MissingTokenException(String message) {
        super(message);
    }
}
