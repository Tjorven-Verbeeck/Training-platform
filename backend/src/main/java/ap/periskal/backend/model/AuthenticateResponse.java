package ap.periskal.backend.model;

import jakarta.xml.bind.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@XmlRootElement(name = "AuthenticateResponse", namespace = "http://tempuri.org/")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
public class AuthenticateResponse {

    @XmlElement(name = "AuthenticateResult", required = true, namespace = "http://tempuri.org/")
    private AuthenticateResult authenticateResult;

    @XmlAccessorType(XmlAccessType.FIELD)
    @Getter
    @Setter
    public static class AuthenticateResult {

        @XmlElement(name = "ID", namespace = "http://tempuri.org/")
        private String id;

        @XmlElement(name = "Username", namespace = "http://tempuri.org/")
        private String username;

        @XmlElement(name = "Password", namespace = "http://tempuri.org/")
        private String password;

        @XmlElement(name = "Firstname", namespace = "http://tempuri.org/")
        private String firstname;

        @XmlElement(name = "Lastname", namespace = "http://tempuri.org/")
        private String lastname;

        @XmlElement(name = "Shipname", namespace = "http://tempuri.org/")
        private String shipname;

        @XmlElement(name = "Role", namespace = "http://tempuri.org/")
        private String role;

        @XmlElementWrapper(name = "Products", namespace = "http://tempuri.org/")
        @XmlElement(name = "string", namespace = "http://tempuri.org/")
        private List<String> products;

        @XmlElement(name = "LoginResult", namespace = "http://tempuri.org/")
        private String loginResult;

        @XmlElement(name = "Skippers", namespace = "http://tempuri.org/")
        private Skippers skippers;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @Getter
    @Setter
    public static class Skippers {
        @XmlElementWrapper(name = "Skippers", namespace = "http://tempuri.org/")
        @XmlElement(name = "Client", namespace = "http://tempuri.org/")
        private List<Client> clients;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @Getter
    @Setter
    public static class Client {
        @XmlElement(name = "ID", namespace = "http://tempuri.org/")
        private String id;

        @XmlElement(name = "Username", namespace = "http://tempuri.org/")
        private String username;

        @XmlElement(name = "Password", namespace = "http://tempuri.org/")
        private String password;

        @XmlElement(name = "Firstname", namespace = "http://tempuri.org/")
        private String firstname;

        @XmlElement(name = "Lastname", namespace = "http://tempuri.org/")
        private String lastname;

        @XmlElement(name = "Shipname", namespace = "http://tempuri.org/")
        private String shipname;

        @XmlElement(name = "Role", namespace = "http://tempuri.org/")
        private String role;

        @XmlElementWrapper(name = "Products", namespace = "http://tempuri.org/")
        @XmlElement(name = "string", namespace = "http://tempuri.org/")
        private List<String> products;
    }

    @Override
    public String toString() {
        return "AuthenticateResponse { authenticateResult = "
                + (authenticateResult != null ? authenticateResult.toString() : "null") + " }";
    }
}
