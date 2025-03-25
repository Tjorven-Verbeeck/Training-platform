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
    private String textEnglish;
    private String base64MediaEnglish;
    private String textDutch;
    private String base64Mediadutch;
    private String textGerman;
    private String base64MediaGerman;
    private String textFrench;
    private String base64MediaFrench;

    private Boolean active;
    private Long moduleId;
}
