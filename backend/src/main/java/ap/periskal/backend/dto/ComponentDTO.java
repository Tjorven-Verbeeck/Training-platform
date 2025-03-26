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

    private Long moduleId;
}
