package ap.periskal.backend.model.soap;

import jakarta.xml.bind.annotation.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@XmlRootElement(name = "Authenticate", namespace = "http://tempuri.org/")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = { "token" })
@Getter
@Setter
@NoArgsConstructor
public class AuthenticateRequest {

    @XmlElement(name = "Token", namespace = "http://tempuri.org/", required = true)
    private String token;

}
