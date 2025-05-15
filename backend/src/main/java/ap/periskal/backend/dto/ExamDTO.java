package ap.periskal.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamDTO {
    private Long id;
    private Long trainingId;
    private String userId;
    private Long examDuration;
    private Long minimumScore;
    private Boolean examActive;
    private LocalDateTime generatedAt;
    private List<QuestionDTO> questions;
}
