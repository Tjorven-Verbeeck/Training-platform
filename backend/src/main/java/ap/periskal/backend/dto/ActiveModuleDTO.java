package ap.periskal.backend.dto;

import java.time.LocalDateTime;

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
public class ActiveModuleDTO {
    private Long id;
    private boolean active;
    private String name;
    private String description;
    private Long trainingID;
    private double progressPercentage;
    private LocalDateTime time;
}
