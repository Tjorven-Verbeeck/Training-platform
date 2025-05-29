package ap.periskal.backend.dto;

import java.util.List;

import ap.periskal.backend.model.Ticket;
import ap.periskal.backend.model.soap.Client;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserDTO {
    private String userId;
    private String username;
    private String role;
    private List<String> products;
    private List<Client> skippers;
    private List<Ticket> tickets;
}
