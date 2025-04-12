package ap.periskal.backend.model.soap;

import jakarta.xml.bind.annotation.*;
import lombok.Getter;
import lombok.Setter;

@XmlRootElement(name = "AuthenticateResponse", namespace = "http://tempuri.org/")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
public class AuthenticateResponse {

    @XmlElement(name = "AuthenticateResult", required = true, namespace = "http://tempuri.org/")
    private AuthenticateResult authenticateResult;

    @Override
    public String toString() {
        return "AuthenticateResponse { authenticateResult = "
                + (authenticateResult != null ? authenticateResult.toString() : "null") + " }";
    }
}