package ap.periskal.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComponentShowDTO {
    private Long id;
    private String text;
    private String mediaType;
    private String base64Media;
    private Boolean active;
    private Long moduleId;
    private Boolean progress;
}
