package ap.periskal.backend.dto;

import java.util.Map;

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
public class ComponentDTO {
    Long id;
    private boolean active;
    private String videoPathEnglish;
    private byte[] imageEnglish;
    private String textEnglish;
    private String videoPathDutch;
    private byte[] imageDutch;
    private String textDutch;
    private String videoPathGerman;
    private byte[] imageGerman;
    private String textGerman;
    private String videoPathFrench;
    private byte[] imageFrench;
    private String textFrench;
    private String mediaType;

    private Long moduleId;

    public void applyVideoPaths(Map<String, String> mediaPaths) {
        if (mediaPaths.get("videoPathEnglish") != null) {
            this.videoPathEnglish = mediaPaths.get("videoPathEnglish");
        }
        if (mediaPaths.get("videoPathDutch") != null) {
            this.videoPathDutch = mediaPaths.get("videoPathDutch");
        }
        if (mediaPaths.get("videoPathGerman") != null) {
            this.videoPathGerman = mediaPaths.get("videoPathGerman");
        }
        if (mediaPaths.get("videoPathFrench") != null) {
            this.videoPathFrench = mediaPaths.get("videoPathFrench");
        }
    }
}