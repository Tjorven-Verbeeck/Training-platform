package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.service.TrainingService;

public class TrainingControllerTest {

    private TrainingController trainingController;
    private TrainingService trainingService;
    private MultipartFile mockFile;

    @BeforeEach
    public void setUp() {
        trainingService = Mockito.mock(TrainingService.class);
        trainingController = new TrainingController(trainingService);
        mockFile = Mockito.mock(MultipartFile.class);
    }

    @Test
    void givenTrainingList_whenGetAllTraining_thenReturnStatusOkAndTrainingList() {

        TrainingBannerAdminDTO training1 = new TrainingBannerAdminDTO(1L, true, "Training 1 English",
                "Description of Training 1 in English", "Training 1 Nederlands",
                "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
                "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
                "Description de la formation 1 en français", "");

        TrainingBannerAdminDTO training2 = new TrainingBannerAdminDTO(2L, true, "Training 2 English",
                "Description of Training 2 in English", "Training 2 Nederlands",
                "Beschrijving van Training 2 in het Nederlands", "Training 2 Deutsch",
                "Beschreibung von Training 2 auf Deutsch", "Formation 2 Français",
                "Description de la formation 2 en français", "");
        List<TrainingBannerAdminDTO> expectedTrainings = Arrays.asList(training1, training2);

        when(trainingService.getAllTraining()).thenReturn(expectedTrainings);

        ResponseEntity<List<TrainingBannerAdminDTO>> result = trainingController.getAllTraining();
        assertEquals(expectedTrainings, result.getBody());
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(trainingService).getAllTraining();

    }

    @Test
    void givenEmptyTrainingList_whenGetAllTraining_thenReturnStatusOkAndEmptyList() {

        when(trainingService.getAllTraining()).thenReturn(Arrays.asList());

        ResponseEntity<List<TrainingBannerAdminDTO>> result = trainingController.getAllTraining();

        assertTrue(result.getBody().isEmpty());
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(trainingService).getAllTraining();
    }

    @Test
    void givenId_whenDeleteTraining_thenReturnStatusNoContent() {
        long id = 1;
        doNothing().when(trainingService).deleteTraining(id);

        ResponseEntity<Void> result = trainingController.deleteTraining(id);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(trainingService).deleteTraining(id);
    }

    @Test
    void givenId_whenDeleteTraining_thenReturnStatusNotFound_whenTrainingNotFound() {
        long id = 1;
        doThrow(new IllegalArgumentException("Training not found")).when(trainingService).deleteTraining(id);

        ResponseEntity<Void> result = trainingController.deleteTraining(id);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        verify(trainingService).deleteTraining(id);
    }

    @Test
    void givenServiceFailure_whenDeleteTraining_thenReturnStatusInternalServerError() {
        long id = 1;
        doThrow(new RuntimeException("Database error")).when(trainingService).deleteTraining(id);

        ResponseEntity<Void> result = trainingController.deleteTraining(id);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        verify(trainingService).deleteTraining(id);
    }

    @Test
    void givenValidId_whenGetTraining_thenReturnTrainingAndStatusOk() {
        long id = 1;
        TrainingBannerAdminDTO training = new TrainingBannerAdminDTO(id, true, "Training 1 English",
                "Description of Training 1 in English", "Training 1 Nederlands",
                "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
                "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
                "Description de la formation 1 en français", "");

        when(trainingService.getTraining(id)).thenReturn(training);

        ResponseEntity<TrainingBannerAdminDTO> response = trainingController.getTraining(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(training, response.getBody());
        verify(trainingService).getTraining(id);
    }

    @Test
    void givenId_whenGetTraining_thenReturnStatusNotFound_whenTrainingNotFound() {
        long id = 1;
        when(trainingService.getTraining(id)).thenThrow(new IllegalArgumentException("Training not found"));

        ResponseEntity<TrainingBannerAdminDTO> response = trainingController.getTraining(id);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(trainingService).getTraining(id);
    }

    @Test
    void givenServiceFailure_whenGetTraining_thenReturnStatusInternalServerError() {
        long id = 1;
        doThrow(new RuntimeException("Database error")).when(trainingService).getTraining(id);

        ResponseEntity<TrainingBannerAdminDTO> response = trainingController.getTraining(id);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(trainingService).getTraining(id);
    }

    // Banner

    // Training save
    @Test
    void givenValidTrainingWithoutFile_whenSaveTraining_thenReturnStatusOk() throws Exception {
        TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "", null, null,
                null, null, null, null, null);
        Training training = new Training(0L, false, "New Training", "Description of new training", "", null, null, null,
                null, null, null, null);
        when(trainingService.createTraining(trainingDTO, null)).thenReturn(training);

        ResponseEntity<Training> response = trainingController.createTraining(trainingDTO, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(training, response.getBody());
        verify(trainingService).createTraining(any(TrainingDTO.class), eq(null));
    }

    @Test
    void givenValidTrainingWithFile_whenSaveTraining_thenReturnStatusOk() throws Exception {
        TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "", null, null,
                null, null, null, null, null);
        Training training = new Training(0L, false, "New Training", "Description of new training", "", null, null, null,
                null, null, null, null);
        when(mockFile.isEmpty()).thenReturn(false);
        when(trainingService.createTraining(trainingDTO, mockFile)).thenReturn(training);

        ResponseEntity<Training> response = trainingController.createTraining(trainingDTO, mockFile);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(training, response.getBody());
        verify(trainingService).createTraining(any(TrainingDTO.class), eq(mockFile));
    }

    @Test
    void givenServiceFailure_whenSaveTraining_thenReturnStatusInternalServiceError() throws Exception {
        TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "", null, null,
                null, null, null, null, null);
        when(mockFile.isEmpty()).thenReturn(false);
        doThrow(new RuntimeException("Database error")).when(trainingService).createTraining(trainingDTO, mockFile);

        when(mockFile.isEmpty()).thenReturn(false);
        doThrow(new RuntimeException("Database error")).when(trainingService).createTraining(any(TrainingDTO.class),
                eq(mockFile));

        ResponseEntity<Training> response = trainingController.createTraining(trainingDTO, mockFile);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(trainingService).createTraining(any(TrainingDTO.class), eq(mockFile));
    }

    @Test
    void givenEmptyFile_whenSaveTraining_thenReturnStatusOk() throws Exception {

        TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "", null, null,
                null, null, null, null, null);
        Training training = new Training(0L, false, "New Training", "Description of new training", "", null, null, null,
                null, null, null, null);
        when(mockFile.isEmpty()).thenReturn(true);
        when(trainingService.createTraining(trainingDTO, mockFile)).thenReturn(training);

        ResponseEntity<Training> response = trainingController.createTraining(trainingDTO, mockFile);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(training, response.getBody());
        verify(trainingService).createTraining(trainingDTO, mockFile);
    }

    @Test
    void givenServiceThrowsException_whenGetAllTraining_thenReturnStatusInternalServerError() {

        when(trainingService.getAllTraining()).thenThrow(new RuntimeException("Database error"));
        ResponseEntity<List<TrainingBannerAdminDTO>> response = trainingController.getAllTraining();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(trainingService).getAllTraining();
    }

    @Test
    void givenValidTraining_whenUpdateTraining_thenReturnStatusOk() throws Exception {
        Long id = 1L;
        Training updatedTraining = new Training(0L, false, "Updated Training", "Updated Description", "", null, null,
                null, null, null, null, null);
        when(trainingService.updateTraining(id, updatedTraining, null)).thenReturn(updatedTraining);

        ResponseEntity<Void> response = trainingController.updateTraining(id, updatedTraining, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(trainingService).updateTraining(id, updatedTraining, null);
    }

    @Test
    void givenServiceFailure_whenUpdateTraining_thenReturnStatusInternalServerError() throws Exception {
        Long id = 1L;
        Training updatedTraining = new Training(0L, false, "Updated Training", "Updated Description", "", null, null,
                null, null, null, null, null);
        doThrow(new RuntimeException("Update failed")).when(trainingService).updateTraining(id, updatedTraining, null);

        ResponseEntity<Void> response = trainingController.updateTraining(id, updatedTraining, null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(trainingService).updateTraining(id, updatedTraining, null);
    }

    @Test
    void givenExistingId_whenGetTrainingById_thenReturnTrainingAndStatusOk() {
        Long id = 1L;

        TrainingBannerAdminDTO existingTraining = new TrainingBannerAdminDTO(id, true, "Training 1 English",
                "Description of Training 1 in English", "Training 1 Nederlands",
                "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
                "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
                "Description de la formation 1 en français", "");
        when(trainingService.getTraining(id)).thenReturn(existingTraining);

        ResponseEntity<TrainingBannerAdminDTO> response = trainingController.getTraining(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(existingTraining, response.getBody());
        verify(trainingService).getTraining(id);
    }

    @Test
    void givenNonExistingId_whenGetTrainingById_thenReturnStatusOkWithNullBody() {
        Long id = 999L;
        when(trainingService.getTraining(id)).thenReturn(null);

        ResponseEntity<TrainingBannerAdminDTO> response = trainingController.getTraining(id);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(trainingService).getTraining(id);
    }

    @Test
    void givenActiveTraining_whenGetActiveTrainingForUser_thenReturnStatusOkAndActiveTrainingList() {

        TrainingBannerDTO training1 = new TrainingBannerDTO(1L, true, "Training 1 English",
                "Description of Training 1 in English", "");

        TrainingBannerDTO training2 = new TrainingBannerDTO(2L, true, "Training 2 English",
                "Description of Training 2 in English", "");
        List<TrainingBannerDTO> expectedTrainings = Arrays.asList(training1, training2);

        when(trainingService.getAllActiveTrainingForUser("en")).thenReturn(expectedTrainings);

        ResponseEntity<List<TrainingBannerDTO>> result = trainingController.getAllActiveTrainingForUser("en");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(expectedTrainings, result.getBody());
        verify(trainingService).getAllActiveTrainingForUser("en");
    }

    @Test
    void givenEmptyActiveTrainingList_whenGetActiveTrainingForUser_thenReturnStatusOkAndEmptyList() {
        when(trainingService.getAllActiveTrainingForUser("en")).thenReturn(Arrays.asList());

        ResponseEntity<List<TrainingBannerDTO>> result = trainingController.getAllActiveTrainingForUser("en");

        assertTrue(result.getBody().isEmpty());
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(trainingService).getAllActiveTrainingForUser("en");
    }

    @Test
    void givenServiceFailure_whenGetActiveTrainingForUser_thenReturnStatusInternalServerError() {
        when(trainingService.getAllActiveTrainingForUser("en")).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<List<TrainingBannerDTO>> result = trainingController.getAllActiveTrainingForUser("en");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertNull(result.getBody());
        verify(trainingService).getAllActiveTrainingForUser("en");
    }

}
