package ap.periskal.backend.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "fleet_exam_request_detail")
public class FleetExamRequestDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "fleet_exam_request_id", nullable = false)
    private FleetExamRequest fleetExamRequest;

    private String skipperId;
    private Long trainingId;
    private Long examPrice;
}