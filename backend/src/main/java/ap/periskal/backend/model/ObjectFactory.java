package ap.periskal.backend.model;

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

    public AuthenticateResponse.AuthenticateResult createAuthenticateResult() {
        return new AuthenticateResponse.AuthenticateResult();
    }
}
