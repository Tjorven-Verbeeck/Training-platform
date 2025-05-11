package ap.periskal.backend.dto;

import lombok.Data;

@Data
public class ExamGenerationRequestDTO {
    private Long trainingId;
    private String userId;
}
