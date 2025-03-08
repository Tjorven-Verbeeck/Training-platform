package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import ap.periskal.backend.service.ComponentService;
import ap.periskal.backend.service.ModuleService;

public class ComponentControllerTest {

    private ComponentController componentController;
    private ComponentService componentService;

    @BeforeEach
    public void setUp() {
        componentService = Mockito.mock(ComponentService.class);
        componentController = new ComponentController(componentService);
    }

}
