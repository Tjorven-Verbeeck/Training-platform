package ap.periskal.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.service.SoapClient;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/skippers")
public class SkipperController {

    private final SoapClient soapClient;

    public SkipperController(SoapClient soapClient) {
        this.soapClient = soapClient;
    }

    @PostMapping
    public ResponseEntity<List<UserDTO>> getSkippers(@RequestBody Credential credentials) {
        log.info("Fetching skippers for user '{}'", credentials.getUsername());
        List<UserDTO> skippers = soapClient.getAllSkippersAsUserDTOs(credentials);
        return ResponseEntity.ok(skippers);
    }
}
