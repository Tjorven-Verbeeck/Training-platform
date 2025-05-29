package ap.periskal.backend.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TrainingBannerDTO {
    private Long id;
    private Boolean active;
    private String name;
    private String description;
    private String bannerBase64;
    private String product;
    private double progressPercentage;
    private Long examDuration;
    private Long minimumExamScore;
    private Long examPrice;
    private boolean examActive;
    private LocalDateTime time;
    private int moduleCount;
}
