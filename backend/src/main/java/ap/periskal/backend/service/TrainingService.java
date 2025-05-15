package ap.periskal.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.OptionDTO;
import ap.periskal.backend.dto.QuestionDTO;
import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.validation.training.DuplicateTrainingException;
import ap.periskal.backend.exception.validation.training.InvalidTrainingDataException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Option;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.TrainingRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final ProgressService progressService;

    @Value("${upload.dir}/training/banner")
    String uploadDirBanner;

    public TrainingService(TrainingRepository trainingRepository, ProgressService progressService) {
        this.trainingRepository = trainingRepository;
        this.progressService = progressService;
    }

    public TrainingDTO createTraining(TrainingDTO trainingDTO, MultipartFile image,
            Map<String, MultipartFile> questionImages)
            throws Exception {
        validateTrainingDTO(trainingDTO);

        if (trainingRepository.existsByNameEnglish(trainingDTO.getNameEnglish())) {
            throw new DuplicateTrainingException(
                    "Training with name '" + trainingDTO.getNameEnglish() + "' already exists");
        }

        if (image != null && !image.isEmpty()) {
            trainingDTO.setBannerPath(GlobalService.createImage(image, uploadDirBanner));
        }

        Training training = Training.builder()
                .active(trainingDTO.isActive())
                .nameEnglish(trainingDTO.getNameEnglish())
                .descriptionEnglish(trainingDTO.getDescriptionEnglish())
                .bannerPath(trainingDTO.getBannerPath())
                .nameDutch(trainingDTO.getNameDutch())
                .descriptionDutch(trainingDTO.getDescriptionDutch())
                .nameGerman(trainingDTO.getNameGerman())
                .descriptionGerman(trainingDTO.getDescriptionGerman())
                .nameFrench(trainingDTO.getNameFrench())
                .descriptionFrench(trainingDTO.getDescriptionFrench())
                .modules(new ArrayList<>())
                .product(trainingDTO.getProduct())
                .build();

        if (trainingDTO.getModules() != null && !trainingDTO.getModules().isEmpty()) {
            List<Module> modules = new ArrayList<>();
            int questionIndex = 0;
            int moduleIndex = 0;
            for (ModuleDTO moduleDTO : trainingDTO.getModules()) {
                Module module = Module.builder()
                        .nameEnglish(moduleDTO.getNameEnglish())
                        .descriptionEnglish(moduleDTO.getDescriptionEnglish())
                        .nameDutch(moduleDTO.getNameDutch())
                        .descriptionDutch(moduleDTO.getDescriptionDutch())
                        .nameGerman(moduleDTO.getNameGerman())
                        .descriptionGerman(moduleDTO.getDescriptionGerman())
                        .nameFrench(moduleDTO.getNameFrench())
                        .descriptionFrench(moduleDTO.getDescriptionFrench())
                        .active(moduleDTO.isActive())
                        .build();

                module.setTraining(training);

                if (moduleDTO.getComponents() != null && !moduleDTO.getComponents().isEmpty()) {
                    List<Component> components = new ArrayList<>();
                    for (ComponentDTO componentDTO : moduleDTO.getComponents()) {
                        Component component = Component.builder()
                                .textEnglish(componentDTO.getTextEnglish())
                                .active(componentDTO.isActive())
                                .imagePathEnglish(componentDTO.getImagePathEnglish())
                                .videoPathEnglish(componentDTO.getVideoPathEnglish())
                                .textDutch(componentDTO.getTextDutch())
                                .imagePathDutch(componentDTO.getImagePathDutch())
                                .videoPathDutch(componentDTO.getVideoPathDutch())
                                .textGerman(componentDTO.getTextGerman())
                                .imagePathGerman(componentDTO.getImagePathGerman())
                                .videoPathGerman(componentDTO.getVideoPathGerman())
                                .textFrench(componentDTO.getTextFrench())
                                .imagePathFrench(componentDTO.getImagePathFrench())
                                .videoPathFrench(componentDTO.getVideoPathFrench())
                                .build();
                        component.setModule(module);
                        components.add(component);
                    }
                    module.setComponents(components);
                }

                if (moduleDTO.getQuestions() != null && !moduleDTO.getQuestions().isEmpty()) {
                    List<Question> questions = new ArrayList<>();
                    for (QuestionDTO questionDTO : moduleDTO.getQuestions()) {
                        Question.QuestionBuilder questionBuilder = Question.builder()
                                .textEnglish(questionDTO.getTextEnglish())
                                .textGerman(questionDTO.getTextGerman())
                                .textFrench(questionDTO.getTextFrench())
                                .textDutch(questionDTO.getTextDutch());

                        if (questionImages != null) {
                            String baseKey = String.format("questionImages[%d][%d]", moduleIndex, questionIndex);

                            MultipartFile enImg = questionImages.get(baseKey + "[en]");
                            MultipartFile deImg = questionImages.get(baseKey + "[de]");
                            MultipartFile frImg = questionImages.get(baseKey + "[fr]");
                            MultipartFile nlImg = questionImages.get(baseKey + "[nl]");

                            if (enImg != null && !enImg.isEmpty()) {
                                questionBuilder.pictureEnglish(toBytes(enImg));
                            }
                            if (deImg != null && !deImg.isEmpty()) {
                                questionBuilder.pictureGerman(toBytes(deImg));
                            }
                            if (frImg != null && !frImg.isEmpty()) {
                                questionBuilder.pictureFrench(toBytes(frImg));
                            }
                            if (nlImg != null && !nlImg.isEmpty()) {
                                questionBuilder.pictureDutch(toBytes(nlImg));
                            }
                        }

                        Question question = questionBuilder.build();
                        question.setModule(module);
                        questionIndex++;

                        if (questionDTO.getOptions() != null && !questionDTO.getOptions().isEmpty()) {
                            List<Option> options = new ArrayList<>();
                            for (OptionDTO optionDTO : questionDTO.getOptions()) {
                                Option option = Option.builder()
                                        .textEnglish(optionDTO.getTextEnglish())
                                        .textGerman(optionDTO.getTextGerman())
                                        .textFrench(optionDTO.getTextFrench())
                                        .textDutch(optionDTO.getTextDutch())
                                        .isCorrect(optionDTO.getIsCorrect())
                                        .build();
                                option.setQuestion(question);
                                options.add(option);
                            }
                            question.setOptions(options);
                        }
                        questions.add(question);
                    }
                    module.setQuestions(questions);
                }
                moduleIndex++;
                modules.add(module);
            }
            training.setModules(modules);
        }

        Training savedTraining = trainingRepository.save(training);
        log.info("Saved training with ID: {}", savedTraining.getId());

        return convertToDTO(savedTraining);
    }

    public TrainingDTO updateTraining(Long id, TrainingDTO trainingDTO, MultipartFile imageFile) throws Exception {
        validateTrainingDTO(trainingDTO);

        Training existingTraining = trainingRepository.findById(id)
                .orElseThrow(() -> new TrainingNotFoundException("Training not found with ID: " + id));

        if (imageFile == null) {
            existingTraining.setBannerPath(null);
        }
        if (!existingTraining.getNameEnglish().equals(trainingDTO.getNameEnglish())
                && trainingRepository.existsByNameEnglish(trainingDTO.getNameEnglish())) {
            throw new DuplicateTrainingException(
                    "Training with name '" + trainingDTO.getNameEnglish() + "' already exists");
        }

        existingTraining.setNameEnglish(trainingDTO.getNameEnglish());
        existingTraining.setDescriptionEnglish(trainingDTO.getDescriptionEnglish());
        existingTraining.setActive(trainingDTO.isActive());
        existingTraining.setNameDutch(trainingDTO.getNameDutch());
        existingTraining.setDescriptionDutch(trainingDTO.getDescriptionDutch());
        existingTraining.setNameGerman(trainingDTO.getNameGerman());
        existingTraining.setDescriptionGerman(trainingDTO.getDescriptionGerman());
        existingTraining.setNameFrench(trainingDTO.getNameFrench());
        existingTraining.setDescriptionFrench(trainingDTO.getDescriptionFrench());
        existingTraining.setProduct(trainingDTO.getProduct());
        existingTraining.setExamDuration(trainingDTO.getExamDuration());
        existingTraining.setMinimumExamScore(trainingDTO.getMinimumExamScore());
        existingTraining.setExamActive(trainingDTO.isExamActive());

        if (imageFile != null && !imageFile.isEmpty()) {
            String bannerPath = GlobalService.createImage(imageFile, uploadDirBanner);
            existingTraining.setBannerPath(bannerPath);
        }

        Training updatedTraining = trainingRepository.save(existingTraining);
        return convertToDTO(updatedTraining);
    }

    public List<TrainingBannerAdminDTO> getAllTraining() {
        List<TrainingBannerAdminDTO> trainings = trainingRepository.findAll()
                .stream()
                .map(training -> convertToAdminBannerDTO(training))
                .collect(Collectors.toList());
        if (trainings.isEmpty()) {
            String message = "No trainings found.";
            log.error(message);
            return new ArrayList<>();
        }
        return trainings;
    }

    public TrainingBannerAdminDTO getTraining(Long id) {
        Training training = trainingRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Cannot find training with id: " + id;
                    log.error(message);
                    return new TrainingNotFoundException(message);
                });
        return convertToAdminBannerDTO(training);
    }

    public List<TrainingBannerDTO> getActiveTrainingsForUser(String lang, String userId) {
        List<TrainingBannerDTO> activeTrainings = trainingRepository.findByActiveTrue()
                .stream()
                .map(training -> convertToTrainingBannerDTO(training, lang, userId))
                .collect(Collectors.toList());
        if (activeTrainings.isEmpty()) {
            String message = "No active trainings found.";
            log.warn(message);
            return new ArrayList<>();
        }
        return activeTrainings;
    }

    private TrainingBannerDTO convertToTrainingBannerDTO(Training training, String lang, String userID) {
        String name, description, bannerPath;

        switch (lang) {
            case "nl":
                if (training.getNameDutch() != null && !training.getNameDutch().isEmpty()) {
                    name = training.getNameDutch();
                    description = training.getDescriptionDutch();
                } else {
                    name = training.getNameEnglish();
                    description = training.getDescriptionEnglish();
                }
                break;
            case "de":
                if (training.getNameGerman() != null && !training.getNameGerman().isEmpty()) {
                    name = training.getNameGerman();
                    description = training.getDescriptionGerman();
                } else {
                    name = training.getNameEnglish();
                    description = training.getDescriptionEnglish();
                }
                break;
            case "fr":
                if (training.getNameFrench() != null && !training.getNameFrench().isEmpty()) {
                    name = training.getNameFrench();
                    description = training.getDescriptionFrench();
                } else {
                    name = training.getNameEnglish();
                    description = training.getDescriptionEnglish();
                }
                break;
            case "en":
            default:
                name = training.getNameEnglish();
                description = training.getDescriptionEnglish();
                break;
        }

        bannerPath = training.getBannerPath();
        return new TrainingBannerDTO(
                training.getId(),
                training.getActive(), name,
                description,
                loadBase64Image(bannerPath),
                training.getProduct(), progressService.calculateTrainingProgress(training.getId(), userID),
                training.getExamDuration(),
                training.getMinimumExamScore(),
                training.isExamActive(),
                progressService.getLatestProgressTimeForTraining(training.getId(), userID));
    }

    private void validateTrainingDTO(TrainingDTO trainingDTO) {
        if (trainingDTO.getNameEnglish() == null || trainingDTO.getNameEnglish().trim().isEmpty()) {
            throw new InvalidTrainingDataException("Training name cannot be null or empty");
        }
        if (trainingDTO.getDescriptionEnglish() == null || trainingDTO.getDescriptionEnglish().trim().isEmpty()) {
            throw new InvalidTrainingDataException("Training description cannot be null or empty");
        }

        if (trainingDTO.getModules() != null) {
            for (ModuleDTO moduleDTO : trainingDTO.getModules()) {
                if (moduleDTO.getNameEnglish() == null || moduleDTO.getNameEnglish().trim().isEmpty()) {
                    throw new InvalidTrainingDataException("Module name in English cannot be null or empty");
                }
                if (moduleDTO.getDescriptionEnglish() == null || moduleDTO.getDescriptionEnglish().trim().isEmpty()) {
                    throw new InvalidTrainingDataException("Module description in English cannot be null or empty");
                }
                if (moduleDTO.getQuestions() != null) {
                    for (QuestionDTO questionDTO : moduleDTO.getQuestions()) {
                        if (questionDTO.getTextEnglish() == null || questionDTO.getTextEnglish().trim().isEmpty()) {
                            throw new InvalidTrainingDataException("Question text in English cannot be null or empty");
                        }
                        if (questionDTO.getOptions() != null) {
                            for (OptionDTO optionDTO : questionDTO.getOptions()) {
                                if (optionDTO.getTextEnglish() == null || optionDTO.getTextEnglish().trim().isEmpty()) {
                                    throw new InvalidTrainingDataException(
                                            "Option text in English cannot be null or empty");
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private TrainingDTO convertToDTO(Training training) {
        return TrainingDTO.builder()
                .id(training.getId())
                .active(training.getActive())
                .nameEnglish(training.getNameEnglish())
                .descriptionEnglish(training.getDescriptionEnglish())
                .bannerPath(training.getBannerPath())
                .nameDutch(training.getNameDutch())
                .descriptionDutch(training.getDescriptionDutch())
                .nameGerman(training.getNameGerman())
                .descriptionGerman(training.getDescriptionGerman())
                .nameFrench(training.getNameFrench())
                .descriptionFrench(training.getDescriptionFrench())
                .product(training.getProduct())
                .examDuration(training.getExamDuration())
                .minimumExamScore(training.getMinimumExamScore())
                .examActive(training.isExamActive())
                .modules(training.getModules() == null ? List.of()
                        : training.getModules().stream()
                                .map(module -> ModuleDTO.builder()
                                        .nameEnglish(module.getNameEnglish())
                                        .descriptionEnglish(module.getDescriptionEnglish())
                                        .nameDutch(module.getNameDutch())
                                        .descriptionDutch(module.getDescriptionDutch())
                                        .nameGerman(module.getNameGerman())
                                        .descriptionGerman(module.getDescriptionGerman())
                                        .nameFrench(module.getNameFrench())
                                        .descriptionFrench(module.getDescriptionFrench())
                                        .active(module.getActive())
                                        .components(module.getComponents() == null ? List.of()
                                                : module.getComponents().stream()
                                                        .map(component -> ComponentDTO.builder()
                                                                .textEnglish(component.getTextEnglish())
                                                                .active(component.getActive())
                                                                .imagePathEnglish(component.getImagePathEnglish())
                                                                .videoPathEnglish(component.getVideoPathEnglish())
                                                                .textDutch(component.getTextDutch())
                                                                .imagePathDutch(component.getImagePathDutch())
                                                                .videoPathDutch(component.getVideoPathDutch())
                                                                .textGerman(component.getTextGerman())
                                                                .imagePathGerman(component.getImagePathGerman())
                                                                .videoPathGerman(component.getVideoPathGerman())
                                                                .textFrench(component.getTextFrench())
                                                                .imagePathFrench(component.getImagePathFrench())
                                                                .videoPathFrench(component.getVideoPathFrench())
                                                                .build())
                                                        .collect(Collectors.toList()))
                                        .questions(module.getQuestions() == null ? List.of()
                                                : module.getQuestions().stream()
                                                        .map(question -> QuestionDTO.builder()
                                                                .textEnglish(question.getTextEnglish())
                                                                .textGerman(question.getTextGerman())
                                                                .textFrench(question.getTextFrench())
                                                                .textDutch(question.getTextDutch())
                                                                .pictureEnglish(question.getPictureEnglish())
                                                                .pictureFrench(question.getPictureFrench())
                                                                .pictureGerman(question.getPictureGerman())
                                                                .pictureDutch(question.getPictureDutch())
                                                                .options(question.getOptions() == null ? List.of()
                                                                        : question.getOptions().stream()
                                                                                .map(option -> OptionDTO.builder()
                                                                                        .textEnglish(
                                                                                                option.getTextEnglish())
                                                                                        .textGerman(
                                                                                                option.getTextGerman())
                                                                                        .textFrench(
                                                                                                option.getTextFrench())
                                                                                        .textDutch(
                                                                                                option.getTextDutch())
                                                                                        .isCorrect(
                                                                                                option.getIsCorrect())
                                                                                        .build())
                                                                                .collect(Collectors.toList()))
                                                                .build())
                                                        .collect(Collectors.toList()))
                                        .build())
                                .collect(Collectors.toList()))
                .build();
    }

    private TrainingBannerAdminDTO convertToAdminBannerDTO(Training training) {
        return new TrainingBannerAdminDTO(
                training.getId(),
                training.getActive(),
                training.getNameEnglish(),
                training.getDescriptionEnglish(),
                training.getNameDutch(),
                training.getDescriptionDutch(),
                training.getNameGerman(),
                training.getDescriptionGerman(),
                training.getNameFrench(),
                training.getDescriptionFrench(),
                loadBase64Image(training.getBannerPath()),
                training.getProduct(),
                training.getExamDuration(),
                training.getMinimumExamScore(),
                training.isExamActive());
    }

    private String loadBase64Image(String path) {
        if (path == null) {
            return null;
        }
        try {
            Path filePath = Paths.get(path).normalize();
            byte[] imageBytes = Files.readAllBytes(filePath);
            return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            return null;
        }
    }

    public TrainingBannerDTO getActiveTrainingForUser(Long id, String lang, String userId) {
        return trainingRepository.findByIdAndActiveTrue(id)
                .map(training -> convertToTrainingBannerDTO(training, lang, userId)).orElse(null);
    }

    private Byte[] toBytes(MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        Byte[] byteObjects = new Byte[bytes.length];
        int i = 0;
        for (byte b : bytes) {
            byteObjects[i++] = b;
        }
        return byteObjects;
    }

}
