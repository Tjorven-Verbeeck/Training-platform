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
        this.imagePathEnglish = mediaPaths.get("imagePathEnglish");
        this.videoPathEnglish = mediaPaths.get("videoPathEnglish");
        this.imagePathDutch = mediaPaths.get("imagePathDutch");
        this.videoPathDutch = mediaPaths.get("videoPathDutch");
        this.imagePathGerman = mediaPaths.get("imagePathGerman");
        this.videoPathGerman = mediaPaths.get("videoPathGerman");
        this.imagePathFrench = mediaPaths.get("imagePathFrench");
        this.videoPathFrench = mediaPaths.get("videoPathFrench");
    }
}