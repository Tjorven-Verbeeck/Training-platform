package ap.periskal.backend.dto;

import java.util.List;

import ap.periskal.backend.model.Module;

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
public class TrainingDTO {
    private boolean active;
    private String nameEnglish;
    private String descriptionEnglish;
    private String bannerPathEnglish;
    private String nameDutch;
    private String descriptionDutch;
    private String bannerPathDutch;
    private String nameGerman;
    private String descriptionGerman;
    private String bannerPathGerman;
    private String nameFrench;
    private String descriptionFrench;
    private String bannerPathFrench;
    private List<Module> modules;
}
