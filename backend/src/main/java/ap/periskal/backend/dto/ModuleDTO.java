package ap.periskal.backend.dto;

import java.util.List;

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
    Long id;
    boolean active;
    String name;
    String description;
    Long trainingID;
    List<ComponentDTO> components;
}
