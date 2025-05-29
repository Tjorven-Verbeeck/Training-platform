package ap.periskal.backend.dto;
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
public class ExamRequestDTO {
    private String skipperId;
    private Long trainingId;
    private List<String> skipperIds;
    private List<Long> trainingIds;
    private String firstName;
    private String lastName;
    private String company;
    private String vatNumber;
    private String email;
    private String address;
}
