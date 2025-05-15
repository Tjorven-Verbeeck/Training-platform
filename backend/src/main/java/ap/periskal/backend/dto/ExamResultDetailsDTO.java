package ap.periskal.backend.dto;

import java.time.LocalDateTime;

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
public class ExamResultDetailsDTO {
    private int score;
    private int maxScore;
    private boolean passed;
    private LocalDateTime submittedAt;
    private long examId;
    private long trainingId;
    private String trainingNameEnglish;
    private String trainingNameGerman;
    private String trainingNameFrench;
    private String trainingNameDutch;
}
