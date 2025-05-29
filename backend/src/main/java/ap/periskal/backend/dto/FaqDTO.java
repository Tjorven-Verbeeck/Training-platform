package ap.periskal.backend.dto;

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
public class FaqDTO {

    private Long id;
    private String question;
    private String answer;
    private String language;

    private String faqEnglish;
    private String answerEnglish;

    private String faqDutch;
    private String answerDutch;

    private String faqFrench;
    private String answerFrench;

    private String faqGerman;
    private String answerGerman;
}
