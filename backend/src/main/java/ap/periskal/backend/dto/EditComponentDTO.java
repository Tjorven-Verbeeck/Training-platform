package ap.periskal.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EditComponentDTO {
    private Long id;
    private String mediaType;
    private String textEnglish;
    private String base64MediaEnglish;
    private String videoPathEnglish;
    private String imagePathEnglish;
    private String textDutch;
    private String base64MediaDutch;
    private String videoPathDutch;
    private String imagePathDutch;
    private String textGerman;
    private String base64MediaGerman;
    private String videoPathGerman;
    private String imagePathGerman;
    private String textFrench;
    private String base64MediaFrench;
    private String videoPathFrench;
    private String imagePathFrench;

    private Boolean active;
    private Long moduleId;
}
