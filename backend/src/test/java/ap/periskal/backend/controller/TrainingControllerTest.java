package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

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

        Training training1 = new Training("Training 1", "Bescrijving van Training 1 van Periskal Academy");
        Training training2 = new Training("Training 2", "Description van Training 2 van Periskal Academy");
        List<Training> expectedTrainings = Arrays.asList(training1, training2);

        when(trainingService.getAllTraining()).thenReturn(expectedTrainings);

        ResponseEntity<List<Training>> result = trainingController.getAllTraining();
        assertEquals(expectedTrainings, result.getBody());
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(trainingService).getAllTraining();

    }

    @Test
    void givenEpmtyTrainingList_whenGetAllTraining_thenReturnStatusOkAndEmptyList() {

        when(trainingService.getAllTraining()).thenReturn(Arrays.asList());

        ResponseEntity<List<Training>> result = trainingController.getAllTraining();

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

    // Banner
    @Test
    void givenValidIdAndFile_whenUploadImage_thenReturnStatusOk() throws Exception {
        long trainingId = 1L;
        doNothing().when(trainingService).saveImage(trainingId, mockFile);

        ResponseEntity<String> response = trainingController.uploadImage(trainingId, mockFile);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Banner added succesfully.", response.getBody());
        verify(trainingService).saveImage(trainingId, mockFile);
    }

    @Test
    void givenServiceFailure_whenUploadImage_thenReturnStatusInternalServerError() throws Exception {
        long trainingId = 1L;
        doThrow(new RuntimeException("Storage failed")).when(trainingService).saveImage(trainingId, mockFile);

        ResponseEntity<String> response = trainingController.uploadImage(trainingId, mockFile);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Failed to upload banner.", response.getBody());
        verify(trainingService).saveImage(trainingId, mockFile);
    }

    @Test
    void givenValidTrainingWithoutFile_whenSaveTraining_thenReturnStatusCreated() throws Exception {
        Training training = new Training("New Training", "Description of new training");
        when(trainingService.saveTraining(training, null)).thenReturn(training);

        ResponseEntity<Void> response = trainingController.saveTraining(training, null);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(null, response.getBody());
        verify(trainingService).saveTraining(training, null);
    }

    @Test
    void givenValidTrainingWithFile_whenSaveTraining_thenReturnStatusCreated() throws Exception {
        Training training = new Training("New Training", "Description of new training");
        when(mockFile.isEmpty()).thenReturn(false);
        when(trainingService.saveTraining(training, mockFile)).thenReturn(training);

        ResponseEntity<Void> response = trainingController.saveTraining(training, mockFile);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(null, response.getBody());
        verify(trainingService).saveTraining(training, mockFile);
    }

    @Test
    void givenServiceFailure_whenSaveTraining_thenReturnStatusInternalServerError() throws Exception {
        Training training = new Training("New Training", "Description of new training");
        when(mockFile.isEmpty()).thenReturn(false);
        doThrow(new RuntimeException("Database error")).when(trainingService).saveTraining(training, mockFile);

        ResponseEntity<Void> response = trainingController.saveTraining(training, mockFile);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(null, response.getBody());
        verify(trainingService).saveTraining(training, mockFile);
    }

    @Test
    void givenValidTraining_whenUpdateTraining_thenReturnStatusOk() throws Exception {
        Long id = 1L;
        Training updatedTraining = new Training("Updated Training", "Updated Description");
        when(trainingService.updateTraining(id, updatedTraining, null)).thenReturn(updatedTraining);

        ResponseEntity<Void> response = trainingController.updateTraining(id, updatedTraining, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(trainingService).updateTraining(id, updatedTraining, null);
    }

    @Test
    void givenServiceFailure_whenUpdateTraining_thenReturnStatusInternalServerError() throws Exception {
        Long id = 1L;
        Training updatedTraining = new Training("Updated Training", "Updated Description");
        doThrow(new RuntimeException("Update failed")).when(trainingService).updateTraining(id, updatedTraining, null);

        ResponseEntity<Void> response = trainingController.updateTraining(id, updatedTraining, null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(trainingService).updateTraining(id, updatedTraining, null);
    }

    @Test
    void givenExistingId_whenGetTrainingById_thenReturnTrainingAndStatusOk() {
        Long id = 1L;
        Training existingTraining = new Training("Existing Training", "Existing Description");
        when(trainingService.getTrainingById(id)).thenReturn(Optional.of(existingTraining));

        ResponseEntity<Training> response = trainingController.getTrainingById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(existingTraining, response.getBody());
        verify(trainingService).getTrainingById(id);
    }

    @Test
    void givenNonExistingId_whenGetTrainingById_thenReturnStatusNotFound() {
        Long id = 1L;
        when(trainingService.getTrainingById(id)).thenReturn(Optional.empty());

        ResponseEntity<Training> response = trainingController.getTrainingById(id);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(trainingService).getTrainingById(id);
    }
}
