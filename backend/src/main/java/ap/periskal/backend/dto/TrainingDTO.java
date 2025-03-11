package ap.periskal.backend.dto;

import java.util.List;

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
public class TrainingDTO {
    private boolean active;
    private String name;
    private String description;
    private String bannerPath;
    private List<Module> modules;
}
