package ap.periskal.backend.model;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exam_requests")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ExamRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String skipperId;
    private Long trainingId;
    private String firstName;
    private String lastName;
    private String company;
    private String vatNumber;
    private String email;
    private String address;
    private LocalDateTime requestDate;
    private Long examPrice;
}
