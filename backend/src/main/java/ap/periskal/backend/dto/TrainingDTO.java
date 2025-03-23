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
    private String bannerPath;
    private String nameDutch;
    private String descriptionDutch;
    private String nameGerman;
    private String descriptionGerman;
    private String nameFrench;
    private String descriptionFrench;
    private List<Module> modules;
}
