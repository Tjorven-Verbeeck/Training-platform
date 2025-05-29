package ap.periskal.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "fleet_exam_request")
public class FleetExamRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String company;
    private String vatNumber;
    private String email;
    private String address;
    private LocalDateTime requestDate;
    private Long totalExamPrice;
}