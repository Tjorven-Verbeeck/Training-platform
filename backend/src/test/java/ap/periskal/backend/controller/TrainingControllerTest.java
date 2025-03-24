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

        TrainingBannerDTO training1 = new TrainingBannerDTO(0L, "Training 1",
                "Bescrijving van Training 1 van Periskal Academy",
                "", false);
        TrainingBannerDTO training2 = new TrainingBannerDTO(0L, "Training 2",
                "Description van Training 2 van Periskal Academy",
                "", false);
        List<TrainingBannerDTO> expectedTrainings = Arrays.asList(training1, training2);

        when(trainingService.getAllTraining()).thenReturn(expectedTrainings);

        ResponseEntity<List<TrainingBannerDTO>> result = trainingController.getAllTraining();
        assertEquals(expectedTrainings, result.getBody());
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(trainingService).getAllTraining();

    }

    @Test
    void givenEmptyTrainingList_whenGetAllTraining_thenReturnStatusOkAndEmptyList() {

        when(trainingService.getAllTraining()).thenReturn(Arrays.asList());

        ResponseEntity<List<TrainingBannerDTO>> result = trainingController.getAllTraining();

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
        TrainingBannerDTO training = new TrainingBannerDTO(id, "Training 1", "Description", "", false);

        when(trainingService.getTraining(id)).thenReturn(training);

        ResponseEntity<TrainingBannerDTO> response = trainingController.getTraining(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(training, response.getBody());
        verify(trainingService).getTraining(id);
    }

    @Test
    void givenId_whenGetTraining_thenReturnStatusNotFound_whenTrainingNotFound() {
        long id = 1;
        when(trainingService.getTraining(id)).thenThrow(new IllegalArgumentException("Training not found"));

        ResponseEntity<TrainingBannerDTO> response = trainingController.getTraining(id);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(trainingService).getTraining(id);
    }

    @Test
    void givenServiceFailure_whenGetTraining_thenReturnStatusInternalServerError() {
        long id = 1;
        doThrow(new RuntimeException("Database error")).when(trainingService).getTraining(id);

        ResponseEntity<TrainingBannerDTO> response = trainingController.getTraining(id);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(trainingService).getTraining(id);
    }

    // Banner

    // Training save
    @Test
    void givenValidTrainingWithoutFile_whenSaveTraining_thenReturnStatusOk() throws Exception {
        TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "", null);
        Training training = new Training(0L, false, "New Training", "Description of new training", "", null);
        when(trainingService.createTraining(trainingDTO, null)).thenReturn(training);

        ResponseEntity<Training> response = trainingController.createTraining(trainingDTO, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(training, response.getBody());
        verify(trainingService).createTraining(any(TrainingDTO.class), eq(null));
    }

    @Test
    void givenValidTrainingWithFile_whenSaveTraining_thenReturnStatusOk() throws Exception {
        TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "", null);
        Training training = new Training(0L, false, "New Training", "Description of new training", "", null);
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
        TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "", null);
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

        TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "", null);
        Training training = new Training(0L, false, "New Training", "Description of new training", "", null);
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
        ResponseEntity<List<TrainingBannerDTO>> response = trainingController.getAllTraining();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(trainingService).getAllTraining();
    }

    @Test
    void givenValidTraining_whenUpdateTraining_thenReturnStatusOk() throws Exception {
        Long id = 1L;
        Training updatedTraining = new Training(0L, false, "Updated Training", "Updated Description", "", null);
        when(trainingService.updateTraining(id, updatedTraining, null)).thenReturn(updatedTraining);

        ResponseEntity<Void> response = trainingController.updateTraining(id, updatedTraining, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(trainingService).updateTraining(id, updatedTraining, null);
    }

    @Test
    void givenServiceFailure_whenUpdateTraining_thenReturnStatusInternalServerError() throws Exception {
        Long id = 1L;
        Training updatedTraining = new Training(0L, false, "Updated Training", "Updated Description", "", null);
        doThrow(new RuntimeException("Update failed")).when(trainingService).updateTraining(id, updatedTraining, null);

        ResponseEntity<Void> response = trainingController.updateTraining(id, updatedTraining, null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(trainingService).updateTraining(id, updatedTraining, null);
    }

    @Test
    void givenExistingId_whenGetTrainingById_thenReturnTrainingAndStatusOk() {
        Long id = 1L;
        TrainingBannerDTO existingTraining = new TrainingBannerDTO(0L, "Existing Training",
                "Existing Description", "", false);
        when(trainingService.getTraining(id)).thenReturn(existingTraining);

        ResponseEntity<TrainingBannerDTO> response = trainingController.getTraining(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(existingTraining, response.getBody());
        verify(trainingService).getTraining(id);
    }

    @Test
    void givenNonExistingId_whenGetTrainingById_thenReturnStatusOkWithNullBody() {
        Long id = 999L;
        when(trainingService.getTraining(id)).thenReturn(null);

        ResponseEntity<TrainingBannerDTO> response = trainingController.getTraining(id);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(trainingService).getTraining(id);
    }

    @Test
    void givenActiveTraining_whenGetActiveTrainingForUser_thenReturnStatusOkAndActiveTrainingList() {
        TrainingBannerDTO training1 = new TrainingBannerDTO(0L, "Active Training 1", "Description of Active Training 1",
                "", false);
        TrainingBannerDTO training2 = new TrainingBannerDTO(0L, "Active Training 2", "Description of Active Training 2",
                "", false);
        List<TrainingBannerDTO> expectedTrainings = Arrays.asList(training1, training2);

        when(trainingService.getActiveTrainingForUser()).thenReturn(expectedTrainings);

        ResponseEntity<List<TrainingBannerDTO>> result = trainingController.getActiveTrainingForUser();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(expectedTrainings, result.getBody());
        verify(trainingService).getActiveTrainingForUser();
    }

    @Test
    void givenEmptyActiveTrainingList_whenGetActiveTrainingForUser_thenReturnStatusOkAndEmptyList() {
        when(trainingService.getActiveTrainingForUser()).thenReturn(Arrays.asList());

        ResponseEntity<List<TrainingBannerDTO>> result = trainingController.getActiveTrainingForUser();

        assertTrue(result.getBody().isEmpty());
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(trainingService).getActiveTrainingForUser();
    }

    @Test
    void givenServiceFailure_whenGetActiveTrainingForUser_thenReturnStatusInternalServerError() {
        when(trainingService.getActiveTrainingForUser()).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<List<TrainingBannerDTO>> result = trainingController.getActiveTrainingForUser();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertNull(result.getBody());
        verify(trainingService).getActiveTrainingForUser();
    }

}
