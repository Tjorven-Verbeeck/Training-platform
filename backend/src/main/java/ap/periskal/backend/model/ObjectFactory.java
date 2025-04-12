package ap.periskal.backend.model;

import ap.periskal.backend.model.soap.AuthenticateRequest;
import ap.periskal.backend.model.soap.AuthenticateResponse;
import ap.periskal.backend.model.soap.AuthenticateResult;
import jakarta.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class ObjectFactory {

    public ObjectFactory() {
    }

    public AuthenticateRequest createAuthenticateRequest() {
        return new AuthenticateRequest();
    }

    public AuthenticateResponse createAuthenticateResponse() {
        return new AuthenticateResponse();
    }

    public AuthenticateResult createAuthenticateResult() {
        return new AuthenticateResult();
    }
}
