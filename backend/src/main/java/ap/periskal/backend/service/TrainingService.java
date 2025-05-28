package ap.periskal.backend.service;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.OptionDTO;
import ap.periskal.backend.dto.QuestionDTO;
import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.exception.io.FileReadException;
import ap.periskal.backend.exception.io.IOException;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.validation.training.DuplicateTrainingException;
import ap.periskal.backend.exception.validation.training.InvalidTrainingDataException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Option;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.TrainingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final ProgressService progressService;
    private final FtpService ftpService;

    public TrainingDTO createTraining(
            TrainingDTO trainingDTO,
            MultipartFile imageFile,
            Map<String, MultipartFile> componentImages,
            Map<String, MultipartFile> componentVideos,
            Map<String, MultipartFile> questionImages) {
        validateTrainingDTO(trainingDTO);

        if (trainingRepository.existsByNameEnglish(trainingDTO.getNameEnglish())) {
            log.error("Duplicate training name: '{}' already exists", trainingDTO.getNameEnglish());
            throw new DuplicateTrainingException(
                    "Training with name '" + trainingDTO.getNameEnglish() + "' already exists");
        }

        Training training = Training.builder()
                .active(trainingDTO.isActive())
                .nameEnglish(trainingDTO.getNameEnglish())
                .descriptionEnglish(trainingDTO.getDescriptionEnglish())
                .nameDutch(trainingDTO.getNameDutch())
                .descriptionDutch(trainingDTO.getDescriptionDutch())
                .nameGerman(trainingDTO.getNameGerman())
                .descriptionGerman(trainingDTO.getDescriptionGerman())
                .nameFrench(trainingDTO.getNameFrench())
                .descriptionFrench(trainingDTO.getDescriptionFrench())
                .modules(new ArrayList<>())
                .product(trainingDTO.getProduct())
                .examDuration(trainingDTO.getExamDuration())
                .minimumExamScore(trainingDTO.getMinimumExamScore())
                .examPrice(trainingDTO.getExamPrice())
                .examActive(trainingDTO.isExamActive())
                .build();

        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                training.setBannerImage(imageFile.getBytes());
            } catch (java.io.IOException e) {
                throw new IOException("failed to set banner image");
            }
        }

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
                    for (int compIndex = 0; compIndex < moduleDTO.getComponents().size(); compIndex++) {
                        ComponentDTO componentDTO = moduleDTO.getComponents().get(compIndex);
                        Component component = Component.builder()
                                .textEnglish(componentDTO.getTextEnglish())
                                .active(componentDTO.isActive())
                                .textDutch(componentDTO.getTextDutch())
                                .textGerman(componentDTO.getTextGerman())
                                .textFrench(componentDTO.getTextFrench())
                                .module(module)
                                .build();

                        for (String lang : List.of("English", "Dutch", "German", "French")) {
                            String imageKey = String.format("componentImages[%d][%d][%s]", moduleIndex, compIndex,
                                    lang);
                            MultipartFile imgFile = componentImages != null ? componentImages.get(imageKey) : null;
                            if (imgFile != null && !imgFile.isEmpty()) {
                                try {
                                    switch (lang) {
                                        case "English":
                                            component.setImageEnglish(imgFile.getBytes());
                                            break;
                                        case "Dutch":
                                            component.setImageDutch(imgFile.getBytes());
                                            break;
                                        case "German":
                                            component.setImageGerman(imgFile.getBytes());
                                            break;
                                        case "French":
                                            component.setImageFrench(imgFile.getBytes());
                                            break;
                                    }
                                } catch (java.io.IOException e) {
                                    log.error("Failed to read image file for component {} in module {}, language {}",
                                            compIndex, moduleIndex, lang);
                                    throw new FileReadException("Failed to read image file for component");
                                }
                            }

                            String videoKey = String.format("componentVideos[%d][%d][%s]", moduleIndex, compIndex,
                                    lang);
                            MultipartFile vidFile = componentVideos != null ? componentVideos.get(videoKey) : null;

                            if (vidFile != null && !vidFile.isEmpty()) {

                                String originalName = vidFile.getOriginalFilename();
                                String ext = originalName != null && originalName.contains(".")
                                        ? originalName.substring(originalName.lastIndexOf('.'))
                                        : "";

                                String uniqueName = UUID.randomUUID().toString() + ext;

                                List<String> updatedFolder;
                                try (InputStream in = vidFile.getInputStream()) {
                                    updatedFolder = ftpService.uploadVideo(uniqueName, in);
                                } catch (java.io.IOException e) {
                                    log.error("Error streaming component video to FTP", e);
                                    throw new FileReadException("Could not upload component video to FTP");
                                }

                                log.info("Now in groep9: {}", updatedFolder);

                                String remotePath = "groep9/" + uniqueName;
                                switch (lang) {
                                    case "English":
                                        component.setVideoPathEnglish(remotePath);
                                        break;
                                    case "Dutch":
                                        component.setVideoPathDutch(remotePath);
                                        break;
                                    case "German":
                                        component.setVideoPathGerman(remotePath);
                                        break;
                                    case "French":
                                        component.setVideoPathFrench(remotePath);
                                        break;
                                }
                            }

                        }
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

    public TrainingDTO updateTraining(
            Long id,
            TrainingDTO trainingDTO,
            MultipartFile imageFile) throws Exception {
        validateTrainingDTO(trainingDTO);

        Training existingTraining = trainingRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Training not found with ID: {}", id);
                    return new TrainingNotFoundException("Training not found with ID: " + id);
                });

        if (imageFile == null) {
            existingTraining.setBannerImage(null);
        }
        if (!existingTraining.getNameEnglish().equals(trainingDTO.getNameEnglish())
                && trainingRepository.existsByNameEnglish(trainingDTO.getNameEnglish())) {
            log.error("Duplicate training name on update: '{}' already exists", trainingDTO.getNameEnglish());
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
        existingTraining.setExamPrice(trainingDTO.getExamPrice());
        existingTraining.setExamActive(trainingDTO.isExamActive());

        if (imageFile != null && !imageFile.isEmpty()) {
            existingTraining.setBannerImage(imageFile.getBytes());
        }

        Training updatedTraining = trainingRepository.save(existingTraining);
        return convertToDTO(updatedTraining);
    }

    public List<TrainingBannerAdminDTO> getAllTraining() {
        List<TrainingBannerAdminDTO> trainings = trainingRepository.findAll()
                .stream()
                .map(this::convertToAdminBannerDTO)
                .toList();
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
                .toList();
        if (activeTrainings.isEmpty()) {
            String message = "No active trainings found.";
            log.warn(message);
            return new ArrayList<>();
        }
        return activeTrainings;
    }

    public TrainingBannerDTO getActiveTrainingForUser(Long id, String lang, String userId) {
        return trainingRepository.findByIdAndActiveTrue(id)
                .map(training -> convertToTrainingBannerDTO(training, lang, userId))
                .orElse(null);
    }

    private TrainingDTO convertToDTO(Training training) {
        return TrainingDTO.builder()
                .id(training.getId())
                .active(training.getActive())
                .nameEnglish(training.getNameEnglish())
                .descriptionEnglish(training.getDescriptionEnglish())
                .nameDutch(training.getNameDutch())
                .descriptionDutch(training.getDescriptionDutch())
                .nameGerman(training.getNameGerman())
                .descriptionGerman(training.getDescriptionGerman())
                .nameFrench(training.getNameFrench())
                .descriptionFrench(training.getDescriptionFrench())
                .product(training.getProduct())
                .examDuration(training.getExamDuration())
                .minimumExamScore(training.getMinimumExamScore())
                .examPrice(training.getExamPrice())
                .examActive(training.isExamActive())
                .modules(training.getModules() == null ? List.of()
                        : training.getModules().stream()
                                .map(module -> ModuleDTO.builder()
                                        .id(module.getId())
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
                                                                .id(component.getId())
                                                                .textEnglish(component.getTextEnglish())
                                                                .active(component.getActive())
                                                                .videoPathEnglish(component.getVideoPathEnglish())
                                                                .textDutch(component.getTextDutch())
                                                                .videoPathDutch(component.getVideoPathDutch())
                                                                .textGerman(component.getTextGerman())
                                                                .videoPathGerman(component.getVideoPathGerman())
                                                                .textFrench(component.getTextFrench())
                                                                .videoPathFrench(component.getVideoPathFrench())
                                                                .mediaType(null)
                                                                .moduleId(module.getId())
                                                                .build())
                                                        .toList())
                                        .questions(module.getQuestions() == null ? List.of()
                                                : module.getQuestions().stream()
                                                        .map(question -> QuestionDTO.builder()
                                                                .id(question.getId())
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
                                                                                        .id(option.getId())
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
                                                                                .toList())
                                                                .build())
                                                        .toList())
                                        .build())
                                .toList())
                .build();
    }

    private TrainingBannerDTO convertToTrainingBannerDTO(Training training, String lang, String userID) {
        String name;
        String description;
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
        int moduleCount = training.getModules() != null ? training.getModules().size() : 0;
        return new TrainingBannerDTO(
                training.getId(),
                training.getActive(),
                name,
                description,
                encodeBannerImage(training.getBannerImage()),
                training.getProduct(),
                progressService.calculateTrainingProgress(training.getId(), userID),
                training.getExamDuration(),
                training.getMinimumExamScore(),
                training.getExamPrice(),
                training.isExamActive(),
                progressService.getLatestProgressTimeForTraining(training.getId(), userID),
                moduleCount);
    }

    private TrainingBannerAdminDTO convertToAdminBannerDTO(Training training) {
        int moduleCount = training.getModules() != null ? training.getModules().size() : 0;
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
                encodeBannerImage(training.getBannerImage()),
                training.getProduct(),
                training.getExamDuration(),
                training.getMinimumExamScore(),
                training.getExamPrice(),
                training.isExamActive(),
                moduleCount);
    }

    private String encodeBannerImage(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            return null;
        }
        return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(imageBytes);
    }

    private Byte[] toBytes(MultipartFile file) {
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (java.io.IOException e) {
            log.error("Failed to read image file: {}", e.getMessage());
            throw new FileReadException("Failed to read image file");
        }
        Byte[] byteObjects = new Byte[bytes.length];
        int i = 0;
        for (byte b : bytes) {
            byteObjects[i++] = b;
        }
        return byteObjects;
    }

    private void validateTrainingDTO(TrainingDTO trainingDTO) {
        if (trainingDTO.getNameEnglish() == null || trainingDTO.getNameEnglish().trim().isEmpty()) {
            log.error("Training name cannot be null or empty");
            throw new InvalidTrainingDataException("Training name cannot be null or empty");
        }
        if (trainingDTO.getDescriptionEnglish() == null || trainingDTO.getDescriptionEnglish().trim().isEmpty()) {
            log.error("Training description cannot be null or empty");
            throw new InvalidTrainingDataException("Training description cannot be null or empty");
        }

        if (trainingDTO.getModules() != null) {
            for (ModuleDTO moduleDTO : trainingDTO.getModules()) {
                if (moduleDTO.getNameEnglish() == null || moduleDTO.getNameEnglish().trim().isEmpty()) {
                    log.error("Module name in English cannot be null or empty: {}", moduleDTO);
                    throw new InvalidTrainingDataException("Module name in English cannot be null or empty");
                }
                if (moduleDTO.getDescriptionEnglish() == null || moduleDTO.getDescriptionEnglish().trim().isEmpty()) {
                    log.error("Module description in English cannot be null or empty: {}", moduleDTO);
                    throw new InvalidTrainingDataException("Module description in English cannot be null or empty");
                }
                if (moduleDTO.getQuestions() != null) {
                    for (QuestionDTO questionDTO : moduleDTO.getQuestions()) {
                        if (questionDTO.getTextEnglish() == null || questionDTO.getTextEnglish().trim().isEmpty()) {
                            log.error("Question text in English cannot be null or empty: {}", questionDTO);
                            throw new InvalidTrainingDataException("Question text in English cannot be null or empty");
                        }
                        if (questionDTO.getOptions() != null) {
                            for (OptionDTO optionDTO : questionDTO.getOptions()) {
                                if (optionDTO.getTextEnglish() == null || optionDTO.getTextEnglish().trim().isEmpty()) {
                                    log.error("Option text in English cannot be null or empty: {} in question: {}",
                                            optionDTO, questionDTO);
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
}