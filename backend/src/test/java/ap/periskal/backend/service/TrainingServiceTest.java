package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.transaction.annotation.Transactional;

import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.TrainingRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional // so the database is empty every different test
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL) // for constructor injection in tests
public class TrainingServiceTest {

    private TrainingRepository trainingRepository;
    private TrainingService trainingService;

    public TrainingServiceTest(TrainingRepository trainingRepository, TrainingService trainingService) {
        this.trainingRepository = trainingRepository;
        this.trainingService = trainingService;
    }

    @BeforeEach
    void setUp() {
        trainingRepository.deleteAll();

        Training training1 = new Training("Training 1", "beschrijving van training 1 van Periskal Academy");
        Training training2 = new Training("Training 2", "beschrijving van training 2 van Periskal Academy");

        trainingRepository.save(training1);
        trainingRepository.save(training2);
    }

    @Test
    void testGetAllTrainingCheckSizeAndName() {

        List<Training> trainings = trainingService.getAllTraining();

        assertEquals(trainings.size(), 2);
        assertEquals(trainings.get(0).getName(), "Training 1");
        assertEquals(trainings.get(1).getName(), "Training 2");

    }

    @Test
    void testGetAllTrainingWrongSizeAndName() {

        List<Training> trainings = trainingService.getAllTraining();

        assertNotEquals(trainings.size(), 1);
        assertNotEquals(trainings.get(0).getName(), "Training 5");
        assertNotEquals(trainings.get(1).getName(), "Training 7");

    }
}
