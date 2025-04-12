package ap.periskal.backend.model.soap;

import jakarta.xml.bind.annotation.*;
import lombok.Getter;
import lombok.Setter;

@XmlRootElement(name = "Authenticate_DongleResponse", namespace = "http://tempuri.org/")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
public class AuthenticateDongleResponse {

    @XmlElement(name = "Authenticate_DongleResult", required = true, namespace = "http://tempuri.org/")
    private AuthenticateResult authenticateDongleResult;

    @Override
    public String toString() {
        return "AuthenticateDongleResponse { authenticateDongleResult = "
                + (authenticateDongleResult != null ? authenticateDongleResult.toString() : "null") + " }";
    }
}