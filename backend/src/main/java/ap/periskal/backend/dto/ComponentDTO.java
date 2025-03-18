package ap.periskal.backend.dto;

import ap.periskal.backend.model.Module;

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
public class ComponentDTO {
    Long id;
    private boolean active;
    private String videoPath;
    private String imagePath;
    private String text;
    private Module module;
}
