package ap.periskal.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainingBannerDTO {
    private Long id;
    private Boolean active;
    private String name;
    private String description;
    private String bannerBase64;
    private boolean active;
}
