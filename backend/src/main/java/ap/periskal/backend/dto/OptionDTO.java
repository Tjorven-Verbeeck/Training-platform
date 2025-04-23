package ap.periskal.backend.dto;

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
public class OptionDTO {
    private Long id;
    private String textEnglish;
    private String textGerman;
    private String textFrench;
    private String textDutch;
    private Boolean isCorrect;
}