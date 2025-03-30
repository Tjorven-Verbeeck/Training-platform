package ap.periskal.backend.testdata;
import java.util.List;
import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;

public class ModuleDTOBuilder {
    private Long id;
    private boolean active = false;
    private String nameEnglish = "Default Module";
    private String descriptionEnglish = "Default Description";
    private String nameDutch;
    private String descriptionDutch;
    private String nameGerman;
    private String descriptionGerman;
    private String nameFrench;
    private String descriptionFrench;
    private Long trainingID;
    private List<ComponentDTO> components;

    public ModuleDTOBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public ModuleDTOBuilder withTrainingID(Long trainingID) {
        this.trainingID = trainingID;
        return this;
    }

    public ModuleDTOBuilder withActive(boolean active) {
        this.active = active;
        return this;
    }

    public ModuleDTOBuilder withNameEnglish(String nameEnglish) {
        this.nameEnglish = nameEnglish;
        return this;
    }

    public ModuleDTOBuilder withNameGerman(String nameGerman) {
        this.nameGerman = nameGerman;
        return this;
    }

    public ModuleDTOBuilder withNameFrench(String nameFrench) {
        this.nameFrench = nameFrench;
        return this;
    }

    public ModuleDTOBuilder withNameDutch(String nameDutch) {
        this.nameDutch = nameDutch;
        return this;
    }

    public ModuleDTOBuilder withDescriptionEnglish(String descriptionEnglish) {
        this.descriptionEnglish = descriptionEnglish;
        return this;
    }

    public ModuleDTOBuilder withDescriptionGerman(String descriptionEnglish) {
        this.descriptionGerman = descriptionEnglish;
        return this;
    }

    public ModuleDTOBuilder withDescriptionFrench(String descriptionFrench) {
        this.descriptionFrench = descriptionFrench;
        return this;
    }

    public ModuleDTOBuilder withDescriptionDutch(String descriptionDutch) {
        this.descriptionDutch = descriptionDutch;
        return this;
    }

    public ModuleDTOBuilder withComponents(List<ComponentDTO> componentDTOs) {
        this.components = componentDTOs;
        return this;
    }

    public ModuleDTO build() {
        return ModuleDTO.builder()
                .id(id)
                .active(active)
                .nameEnglish(nameEnglish)
                .descriptionEnglish(descriptionEnglish)
                .nameDutch(nameDutch)
                .descriptionDutch(descriptionDutch)
                .nameGerman(nameGerman)
                .descriptionGerman(descriptionGerman)
                .nameFrench(nameFrench)
                .descriptionFrench(descriptionFrench)
                .trainingID(trainingID)
                .components(components)
                .build();
    }


}
