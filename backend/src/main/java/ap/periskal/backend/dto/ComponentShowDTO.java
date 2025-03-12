package ap.periskal.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComponentShowDTO {
    private Long id;
    private String text;
    private String mediaType;
    private String base64Media;
}
