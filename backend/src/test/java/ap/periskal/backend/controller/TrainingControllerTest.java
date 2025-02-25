package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import ap.periskal.backend.model.Training;
import ap.periskal.backend.service.TrainingService;

public class TrainingControllerTest {

    private TrainingController trainingController;
    private TrainingService trainingService;

    @BeforeEach
    public void setUp() {
        trainingService = Mockito.mock(TrainingService.class);
        trainingController = new TrainingController(trainingService);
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

}
