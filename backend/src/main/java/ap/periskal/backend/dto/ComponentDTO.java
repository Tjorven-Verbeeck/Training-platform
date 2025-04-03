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
    private String imagePathEnglish;
    private String textEnglish;
    private String videoPathDutch;
    private String imagePathDutch;
    private String textDutch;
    private String videoPathGerman;
    private String imagePathGerman;
    private String textGerman;
    private String videoPathFrench;
    private String imagePathFrench;
    private String textFrench;
    private String mediaType;

    private Long moduleId;

    public void applyMediaPaths(Map<String, String> mediaPaths) {
        if (mediaPaths.get("imagePathEnglish") != null || mediaPaths.get("videoPathEnglish") != null) {
            this.imagePathEnglish = mediaPaths.get("imagePathEnglish");
            this.videoPathEnglish = mediaPaths.get("videoPathEnglish");
        }
        if (mediaPaths.get("imagePathDutch") != null || mediaPaths.get("videoPathDutch") != null) {
            this.imagePathDutch = mediaPaths.get("imagePathDutch");
            this.videoPathDutch = mediaPaths.get("videoPathDutch");
        }
        if (mediaPaths.get("imagePathGerman") != null || mediaPaths.get("videoPathGerman") != null) {
            this.imagePathGerman = mediaPaths.get("imagePathGerman");
            this.videoPathGerman = mediaPaths.get("videoPathGerman");
        }
        if (mediaPaths.get("imagePathFrench") != null || mediaPaths.get("videoPathFrench") != null) {
            this.imagePathFrench = mediaPaths.get("imagePathFrench");
            this.videoPathFrench = mediaPaths.get("videoPathFrench");
        }
    }
}