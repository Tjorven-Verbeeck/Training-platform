package ap.periskal.backend.testdata;

import ap.periskal.backend.dto.ComponentDTO;

public class ComponentDTOBuilder {
    private Long id;
    private boolean active = false;
    private String textEnglish = "Default Text English";
    private String videoPathEnglish;
    private String imagePathEnglish;
    private String textDutch;
    private String videoPathDutch;
    private String imagePathDutch;
    private String textGerman;
    private String videoPathGerman;
    private String imagePathGerman;
    private String textFrench;
    private String videoPathFrench;
    private String imagePathFrench;
    private Long moduleId;

    public ComponentDTOBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public ComponentDTOBuilder withActive(boolean active) {
        this.active = active;
        return this;
    }

    public ComponentDTOBuilder withTextEnglish(String textEnglish) {
        this.textEnglish = textEnglish;
        return this;
    }

    public ComponentDTOBuilder withVideoPathEnglish(String videoPathEnglish) {
        this.videoPathEnglish = videoPathEnglish;
        return this;
    }

    public ComponentDTOBuilder withImagePathEnglish(String imagePathEnglish) {
        this.imagePathEnglish = imagePathEnglish;
        return this;
    }

    public ComponentDTOBuilder withTextDutch(String textDutch) {
        this.textDutch = textDutch;
        return this;
    }

    public ComponentDTOBuilder withVideoPathDutch(String videoPathDutch) {
        this.videoPathDutch = videoPathDutch;
        return this;
    }

    public ComponentDTOBuilder withImagePathDutch(String imagePathDutch) {
        this.imagePathDutch = imagePathDutch;
        return this;
    }

    public ComponentDTOBuilder withTextGerman(String textGerman) {
        this.textGerman = textGerman;
        return this;
    }

    public ComponentDTOBuilder withVideoPathGerman(String videoPathGerman) {
        this.videoPathGerman = videoPathGerman;
        return this;
    }

    public ComponentDTOBuilder withImagePathGerman(String imagePathGerman) {
        this.imagePathGerman = imagePathGerman;
        return this;
    }

    public ComponentDTOBuilder withTextFrench(String textFrench) {
        this.textFrench = textFrench;
        return this;
    }

    public ComponentDTOBuilder withVideoPathFrench(String videoPathFrench) {
        this.videoPathFrench = videoPathFrench;
        return this;
    }

    public ComponentDTOBuilder withImagePathFrench(String imagePathFrench) {
        this.imagePathFrench = imagePathFrench;
        return this;
    }

    public ComponentDTOBuilder withModuleId(Long moduleId) {
        this.moduleId = moduleId;
        return this;
    }

    public ComponentDTO build() {
        return ComponentDTO.builder()
                .id(id)
                .active(active)
                .textEnglish(textEnglish)
                .videoPathEnglish(videoPathEnglish)
                .imagePathEnglish(imagePathEnglish)
                .textDutch(textDutch)
                .videoPathDutch(videoPathDutch)
                .imagePathDutch(imagePathDutch)
                .textGerman(textGerman)
                .videoPathGerman(videoPathGerman)
                .imagePathGerman(imagePathGerman)
                .textFrench(textFrench)
                .videoPathFrench(videoPathFrench)
                .imagePathFrench(imagePathFrench)
                .moduleId(moduleId)
                .build();
    }
}
