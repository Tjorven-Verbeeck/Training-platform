package ap.periskal.backend.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Builder
public class ResponseDTO {
    private Long id;
    private String message;
    private String senderUserId;
    private LocalDateTime timestamp;
}
