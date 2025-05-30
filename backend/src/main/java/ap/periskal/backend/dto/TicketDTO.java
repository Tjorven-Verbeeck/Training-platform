package ap.periskal.backend.dto;

import java.time.LocalDateTime;

import ap.periskal.backend.model.TicketState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class TicketDTO {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String priority;
    private LocalDateTime creationDate;
    private TicketState state;
    private String userId;
}
