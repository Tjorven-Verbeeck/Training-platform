package ap.periskal.backend.testdata;

import java.util.List;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.TrainingDTO;

public class TrainingDTOBuilder {
    private Long id;
    private boolean active = false;
    private String nameEnglish = "Default Training";
    private String descriptionEnglish = "Default Description";
    private String bannerPath = "";
    private String nameDutch;
    private String descriptionDutch;
    private String nameGerman;
    private String descriptionGerman;
    private String nameFrench;
    private String descriptionFrench;
    private List<ModuleDTO> modules;

    public TrainingDTOBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TrainingDTOBuilder withActive(boolean active) {
        this.active = active;
        return this;
    }

    public TrainingDTOBuilder withNameEnglish(String nameEnglish) {
        this.nameEnglish = nameEnglish;
        return this;
    }

    public TrainingDTOBuilder withBannerPath(String bannerPath) {
        this.bannerPath = bannerPath;
        return this;
    }

    public TrainingDTOBuilder withNameGerman(String nameGerman) {
        this.nameGerman = nameGerman;
        return this;
    }

    public TrainingDTOBuilder withNameFrench(String nameFrench) {
        this.nameFrench = nameFrench;
        return this;
    }

    public TrainingDTOBuilder withNameDutch(String nameDutch) {
        this.nameDutch = nameDutch;
        return this;
    }

    public TrainingDTOBuilder withDescriptionEnglish(String descriptionEnglish) {
        this.descriptionEnglish = descriptionEnglish;
        return this;
    }

    public TrainingDTOBuilder withDescriptionGerman(String descriptionGerman) {
        this.descriptionGerman = descriptionGerman;
        return this;
    }

    public TrainingDTOBuilder withDescriptionFrench(String descriptionFrench) {
        this.descriptionFrench = descriptionFrench;
        return this;
    }

    public TrainingDTOBuilder withDescriptionDutch(String descriptionDutch) {
        this.descriptionDutch = descriptionDutch;
        return this;
    }

    public TrainingDTOBuilder withModules(List<ModuleDTO> modules) {
        this.modules = modules;
        return this;
    }

    public TrainingDTO build() {
        return TrainingDTO.builder()
                .id(id)
                .active(active)
                .nameEnglish(nameEnglish)
                .descriptionEnglish(descriptionEnglish)
                .bannerPath(bannerPath)
                .nameDutch(nameDutch)
                .descriptionDutch(descriptionDutch)
                .nameGerman(nameGerman)
                .descriptionGerman(descriptionGerman)
                .nameFrench(nameFrench)
                .descriptionFrench(descriptionFrench)
                .modules(modules)
                .build();
    }
}
