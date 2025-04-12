package ap.periskal.backend.model.soap;

import jakarta.xml.bind.annotation.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@XmlRootElement(name = "Authenticate_Dongle", namespace = "http://tempuri.org/")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = { "dongle" })
@Getter
@Setter
@NoArgsConstructor
public class AuthenticateDongleRequest {

    @XmlElement(name = "Dongle", namespace = "http://tempuri.org/", required = true)
    private String dongle;

}