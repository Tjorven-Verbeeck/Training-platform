package ap.periskal.backend.model;

import java.util.List;

import ap.periskal.backend.model.soap.Client; //
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class User {
    private String username;
    private String role;
    private List<String> products;
    private List<Client> skippers; //
}
