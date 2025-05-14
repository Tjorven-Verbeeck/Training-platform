package ap.periskal.backend.dto;

import java.util.List;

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
public class QuestionDTO {
    private Long id;
    private String textEnglish;
    private String textGerman;
    private String textFrench;
    private String textDutch;
    private String pictureEnglishBase64;
    private String pictureGermanBase64;
    private String pictureFrenchBase64;
    private String pictureDutchBase64;
    private Byte[] pictureEnglish;
    private Byte[] pictureGerman;
    private Byte[] pictureFrench;
    private Byte[] pictureDutch;
    private List<OptionDTO> options;
}
