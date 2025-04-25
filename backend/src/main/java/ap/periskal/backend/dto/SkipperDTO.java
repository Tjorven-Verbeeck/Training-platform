package ap.periskal.backend.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Builder
public class SkipperDTO {
    private String userId;
    private String username;
    
    private String firstname;
    private String lastname;
    private String shipname;
    private String role;
    
    private List<String> products;

    private List<TrainingBannerDTO> trainings;
}
