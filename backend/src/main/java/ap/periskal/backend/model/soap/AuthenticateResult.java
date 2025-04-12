package ap.periskal.backend.model.soap;

import jakarta.xml.bind.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@XmlType(name = "AuthenticateResult", namespace = "http://tempuri.org/")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
public class AuthenticateResult {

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