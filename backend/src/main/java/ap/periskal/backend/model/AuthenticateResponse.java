package ap.periskal.backend.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import lombok.Getter;
import lombok.Setter;

@XmlRootElement(name = "AuthenticateResponse", namespace = "http://tempuri.org/")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
public class AuthenticateResponse {

    @XmlElement(name = "AuthenticateResult", required = true)
    private AuthenticateResult authenticateResult;

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class AuthenticateResult {

        @XmlElement(name = "ID")
        private String id;

        @XmlElement(name = "Username")
        private String username;

        @XmlElement(name = "Password")
        private String password;

        @XmlElement(name = "Firstname")
        private String firstname;

        @XmlElement(name = "Lastname")
        private String lastname;

        @XmlElement(name = "Shipname")
        private String shipname;

        @XmlElement(name = "Role")
        private String role;

    }

    @Override
    public String toString() {
        return "AuthenticateResponse { authenticateResult = "
                + (authenticateResult != null ? authenticateResult.toString() : "null") + " }";
    }

}
