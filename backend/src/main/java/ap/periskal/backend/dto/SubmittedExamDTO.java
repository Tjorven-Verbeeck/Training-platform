package ap.periskal.backend.dto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Builder
public class SubmittedExamDTO {
    private Long examId;
    private String userId;
    private Map<Long, List<Long>> answers;
}
