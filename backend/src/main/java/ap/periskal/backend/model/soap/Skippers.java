package ap.periskal.backend.model.soap;

import jakarta.xml.bind.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@XmlType(name = "Skippers", namespace = "http://tempuri.org/")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
public class Skippers {
    @XmlElement(name = "Client", namespace = "http://tempuri.org/")
    private List<Client> clients;
}