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
public class ModuleDTO {
    private Long id;
    private boolean active;
    private Long questionAmount;
    private String nameEnglish;
    private String descriptionEnglish;
    private String nameDutch;
    private String descriptionDutch;
    private String nameGerman;
    private String descriptionGerman;
    private String nameFrench;
    private String descriptionFrench;
    private Long trainingID;
    private List<ComponentDTO> components;
    private List<QuestionDTO> questions;
}
