package ap.periskal.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComponentShowAdminDTO {
    private Long id;
    private String mediaType;
    private String base64MediaFrench;
    private String base64MediaEnglish;
    private String base64MediaDutch;
    private String base64MediaGerman;
    private String videoPathEnglish;
    private String videoPathFrench;
    private String videoPathDutch;
    private String videoPathGerman;
    private String textEnglish;
    private String textDutch;
    private String textGerman;
    private String textFrench;
    private Boolean active;
    private Long moduleId;
}
