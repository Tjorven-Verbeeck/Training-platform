package ap.periskal.backend.dto;

import java.util.List;

import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Training;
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
public class ModuleDTO {
    boolean active;
    String name;
    String description;
    Training training;
    List<Component> components;
}
