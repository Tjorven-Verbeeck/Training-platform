package ap.periskal.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TrainingBannerAdminDTO {
    private Long id;
    private Boolean active;
    private String nameEnglish;
    private String descriptionEnglish;
    private String nameDutch;
    private String descriptionDutch;
    private String nameGerman;
    private String descriptionGerman;
    private String nameFrench;
    private String descriptionFrench;
    private String bannerBase64;
    private String product;
    private Long examDuration;
    private Long minimumExamScore;
    private Long examPrice;
    private boolean examActive;
    private int moduleCount;
}
