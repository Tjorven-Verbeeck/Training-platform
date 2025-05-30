package ap.periskal.backend.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ActiveModuleDTO;
import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.OptionDTO;
import ap.periskal.backend.dto.QuestionDTO;
import ap.periskal.backend.exception.io.FileReadException;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.validation.module.InvalidModuleDataException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Option;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final TrainingRepository trainingRepository;
    private final ProgressService progressService;

    @Value("${upload.dir}/component/video")
    private String uploadDirVideo;

    public ModuleDTO createModule(
            ModuleDTO moduleDTO,
            Map<String, MultipartFile> componentImages,
            Map<String, MultipartFile> componentVideos,
            Map<String, MultipartFile> questionImages) throws Exception {

        validateModuleDTO(moduleDTO);

        if (moduleDTO.getTrainingID() == null) {
            log.warn("Training ID is null");
            throw new TrainingNotFoundException("Training ID cannot be null");
        }

        Training training = trainingRepository.findById(moduleDTO.getTrainingID())
                .orElseThrow(() -> {
                    String msg = "Training not found with ID: " + moduleDTO.getTrainingID();
                    log.error(msg);
                    return new TrainingNotFoundException(msg);
                });

        Module module = Module.builder()
                .nameEnglish(moduleDTO.getNameEnglish())
                .descriptionEnglish(moduleDTO.getDescriptionEnglish())
                .nameGerman(moduleDTO.getNameGerman())
                .descriptionGerman(moduleDTO.getDescriptionGerman())
                .nameFrench(moduleDTO.getNameFrench())
                .descriptionFrench(moduleDTO.getDescriptionFrench())
                .nameDutch(moduleDTO.getNameDutch())
                .descriptionDutch(moduleDTO.getDescriptionDutch())
                .active(moduleDTO.isActive())
                .training(training)
                .build();

        if (moduleDTO.getComponents() != null && !moduleDTO.getComponents().isEmpty()) {
            List<Component> components = new ArrayList<>();
            for (int i = 0; i < moduleDTO.getComponents().size(); i++) {
                ComponentDTO cDto = moduleDTO.getComponents().get(i);
                Component component = Component.builder()
                        .textEnglish(cDto.getTextEnglish())
                        .active(cDto.isActive())
                        .textDutch(cDto.getTextDutch())
                        .textGerman(cDto.getTextGerman())
                        .textFrench(cDto.getTextFrench())
                        .module(module)
                        .build();

                for (String lang : List.of("English", "Dutch", "German", "French")) {
                    String imageKey = String.format("componentImages[%d][%s]", i, lang);
                    if (componentImages != null && componentImages.containsKey(imageKey)) {
                        MultipartFile imgFile = componentImages.get(imageKey);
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
                            } catch (IOException e) {
                                throw new FileReadException(
                                        "Failed to read image file for component " + i + ", language " + lang);
                            }
                        }
                    }

                    String videoKey = String.format("componentVideos[%d][%s]", i, lang);
                    if (componentVideos != null && componentVideos.containsKey(videoKey)) {
                        MultipartFile vidFile = componentVideos.get(videoKey);
                        if (vidFile != null && !vidFile.isEmpty()) {
                            Map<String, String> videoPaths = GlobalService.saveMedia(vidFile, uploadDirVideo, lang);
                            String path = videoPaths.get("videoPath" + lang);
                            switch (lang) {
                                case "English":
                                    component.setVideoPathEnglish(path);
                                    break;
                                case "Dutch":
                                    component.setVideoPathDutch(path);
                                    break;
                                case "German":
                                    component.setVideoPathGerman(path);
                                    break;
                                case "French":
                                    component.setVideoPathFrench(path);
                                    break;
                            }
                        }
                    }
                }

                components.add(component);
            }
            module.setComponents(components);
        }

        if (moduleDTO.getQuestions() != null && !moduleDTO.getQuestions().isEmpty()) {
            List<Question> questions = new ArrayList<>();
            for (int qIndex = 0; qIndex < moduleDTO.getQuestions().size(); qIndex++) {
                QuestionDTO qDto = moduleDTO.getQuestions().get(qIndex);
                Question.QuestionBuilder qb = Question.builder()
                        .textEnglish(qDto.getTextEnglish())
                        .textGerman(qDto.getTextGerman())
                        .textFrench(qDto.getTextFrench())
                        .textDutch(qDto.getTextDutch())
                        .module(module);

                if (questionImages != null) {
                    String baseKey = String.format("questionImages[0][%d]", qIndex);
                    MultipartFile en = questionImages.get(baseKey + "[en]");
                    MultipartFile de = questionImages.get(baseKey + "[de]");
                    MultipartFile fr = questionImages.get(baseKey + "[fr]");
                    MultipartFile nl = questionImages.get(baseKey + "[nl]");
                    if (en != null && !en.isEmpty())
                        qb.pictureEnglish(toBytes(en));
                    if (de != null && !de.isEmpty())
                        qb.pictureGerman(toBytes(de));
                    if (fr != null && !fr.isEmpty())
                        qb.pictureFrench(toBytes(fr));
                    if (nl != null && !nl.isEmpty())
                        qb.pictureDutch(toBytes(nl));
                }

                Question question = qb.build();

                if (qDto.getOptions() != null && !qDto.getOptions().isEmpty()) {
                    List<Option> options = qDto.getOptions().stream()
                            .map(oDto -> Option.builder()
                                    .textEnglish(oDto.getTextEnglish())
                                    .textGerman(oDto.getTextGerman())
                                    .textFrench(oDto.getTextFrench())
                                    .textDutch(oDto.getTextDutch())
                                    .isCorrect(oDto.getIsCorrect())
                                    .question(question)
                                    .build())
                            .collect(Collectors.toList());
                    question.setOptions(options);
                }

                questions.add(question);
            }
            module.setQuestions(questions);
        }

        Module saved = moduleRepository.save(module);
        return convertToDTO(saved);
    }

    public ModuleDTO updateModule(ModuleDTO moduleDTO, Map<String, MultipartFile> componentImages,
            Map<String, MultipartFile> componentVideos, Map<String, MultipartFile> questionImages) throws Exception {
        validateModuleDTO(moduleDTO);
        Module module = moduleRepository.findById(moduleDTO.getId())
                .orElseThrow(() -> {
                    String msg = "Module not found with ID: " + moduleDTO.getId();
                    log.error(msg);
                    return new ModuleNotFoundException(msg);
                });
        Long questionAmount = moduleDTO.getQuestionAmount();
        long maxQuestions = moduleDTO.getQuestions() != null ? moduleDTO.getQuestions().size() : 0;
        if (questionAmount != null && questionAmount > maxQuestions) {
            log.warn("questionAmount {} exceeds available questions {}", questionAmount, maxQuestions);
            questionAmount = maxQuestions;
        }
        if (questionAmount == null) {
            questionAmount = maxQuestions;
        }

        module.setNameEnglish(moduleDTO.getNameEnglish());
        module.setDescriptionEnglish(moduleDTO.getDescriptionEnglish());
        module.setNameDutch(moduleDTO.getNameDutch());
        module.setDescriptionDutch(moduleDTO.getDescriptionDutch());
        module.setNameGerman(moduleDTO.getNameGerman());
        module.setDescriptionGerman(moduleDTO.getDescriptionGerman());
        module.setNameFrench(moduleDTO.getNameFrench());
        module.setDescriptionFrench(moduleDTO.getDescriptionFrench());
        module.setQuestionAmount(moduleDTO.getQuestionAmount());
        module.setActive(moduleDTO.isActive());

        if (moduleDTO.getQuestions() != null) {
            module.getQuestions().clear();
            List<Question> updated = new ArrayList<>();
            for (int qIndex = 0; qIndex < moduleDTO.getQuestions().size(); qIndex++) {
                QuestionDTO qDto = moduleDTO.getQuestions().get(qIndex);
                Question.QuestionBuilder qb = Question.builder()
                        .id(qDto.getId())
                        .textEnglish(qDto.getTextEnglish())
                        .textGerman(qDto.getTextGerman())
                        .textFrench(qDto.getTextFrench())
                        .textDutch(qDto.getTextDutch())
                        .pictureEnglish(qDto.getPictureEnglish())
                        .pictureGerman(qDto.getPictureGerman())
                        .pictureFrench(qDto.getPictureFrench())
                        .pictureDutch(qDto.getPictureDutch())
                        .module(module);

                if (questionImages != null) {
                    String baseKey = String.format("questionImages[0][%d]", qIndex);
                    MultipartFile en = questionImages.get(baseKey + "[en]");
                    MultipartFile de = questionImages.get(baseKey + "[de]");
                    MultipartFile fr = questionImages.get(baseKey + "[fr]");
                    MultipartFile nl = questionImages.get(baseKey + "[nl]");
                    if (en != null && !en.isEmpty()) {
                        qb.pictureEnglish(toBytes(en));
                    }
                    if (de != null && !de.isEmpty()) {
                        qb.pictureGerman(toBytes(de));
                    }
                    if (fr != null && !fr.isEmpty()) {
                        qb.pictureFrench(toBytes(fr));
                    }
                    if (nl != null && !nl.isEmpty()) {
                        qb.pictureDutch(toBytes(nl));
                    }
                }

                Question question = qb.build();
                if (qDto.getOptions() != null && !qDto.getOptions().isEmpty()) {
                    List<Option> options = qDto.getOptions().stream()
                            .map(oDto -> Option.builder()
                                    .textEnglish(oDto.getTextEnglish())
                                    .textGerman(oDto.getTextGerman())
                                    .textFrench(oDto.getTextFrench())
                                    .textDutch(oDto.getTextDutch())
                                    .isCorrect(oDto.getIsCorrect())
                                    .question(question)
                                    .build())
                            .collect(Collectors.toList());
                    question.setOptions(options);
                }
                updated.add(question);
            }
            module.getQuestions().addAll(updated);
        }

        Module saved = moduleRepository.save(module);
        return convertToDTO(saved);
    }

    public List<ModuleDTO> getModulesForTraining(Long id) {
        List<Module> modules = moduleRepository.findByTraining_id(id);
        if (modules == null || modules.isEmpty()) {
            String message = "No modules found for training ID: " + id;
            log.warn(message);
            throw new ModuleNotFoundException(message);
        }
        return modules.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<ActiveModuleDTO> getActiveModulesForTraining(Long id, String lang, String userID) {
        List<Module> modules = moduleRepository.findByTraining_IdAndActiveTrue(id);
        if (modules == null || modules.isEmpty()) {
            throw new IllegalArgumentException("No modules found for training ID: " + id);
        }
        return modules.stream()
                .map(module -> convertToActiveDTO(module, lang, userID))
                .toList();
    }

    public ModuleDTO getModuleDTO(Long id) {
        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Module not found with ID: " + id;
                    log.error(message);
                    return new ModuleNotFoundException(message);
                });
        return convertToDTO(module);
    }

    private ModuleDTO convertToDTO(Module module) {
        return ModuleDTO.builder()
                .id(module.getId())
                .active(module.getActive())
                .questionAmount(module.getQuestionAmount())
                .nameEnglish(module.getNameEnglish())
                .descriptionEnglish(module.getDescriptionEnglish())
                .nameGerman(module.getNameGerman())
                .descriptionGerman(module.getDescriptionGerman())
                .nameFrench(module.getNameFrench())
                .descriptionFrench(module.getDescriptionFrench())
                .nameDutch(module.getNameDutch())
                .descriptionDutch(module.getDescriptionDutch())
                .trainingID(module.getTraining().getId())
                .components(module.getComponents().stream()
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
                .questions(module.getQuestions().stream()
                        .map(question -> QuestionDTO.builder()
                                .id(question.getId())
                                .textEnglish(question.getTextEnglish())
                                .textGerman(question.getTextGerman())
                                .textFrench(question.getTextFrench())
                                .textDutch(question.getTextDutch())
                                .pictureEnglish(question.getPictureEnglish())
                                .pictureGerman(question.getPictureGerman())
                                .pictureFrench(question.getPictureFrench())
                                .pictureDutch(question.getPictureDutch())
                                .options(question.getOptions().stream()
                                        .map(option -> OptionDTO.builder()
                                                .id(option.getId())
                                                .textEnglish(option.getTextEnglish())
                                                .textGerman(option.getTextGerman())
                                                .textFrench(option.getTextFrench())
                                                .textDutch(option.getTextDutch())
                                                .isCorrect(option.getIsCorrect())
                                                .build())
                                        .toList())
                                .build())
                        .toList())
                .build();
    }

    public ActiveModuleDTO convertToActiveDTO(Module module, String lang, String userId) {
        String name = "";
        String description = "";

        switch (lang) {
            case "nl":
                name = module.getNameDutch();
                description = module.getDescriptionDutch();
                break;
            case "de":
                name = module.getNameGerman();
                description = module.getDescriptionGerman();
                break;
            case "fr":
                name = module.getNameFrench();
                description = module.getDescriptionFrench();
                break;
            case "en":
                name = module.getNameEnglish();
                description = module.getDescriptionEnglish();
                break;
            default:
                name = module.getNameEnglish();
                description = module.getDescriptionEnglish();
                break;
        }
        if (name == null || name.isEmpty()) {
            name = module.getNameEnglish();
            description = module.getDescriptionEnglish();
        }
        return ActiveModuleDTO.builder()
                .id(module.getId())
                .active(module.getActive())
                .name(name)
                .description(description)
                .trainingID(module.getTraining().getId())
                .progress(progressService.checkModuleProgress(module, userId))
                .time(progressService.getLatestProgressTimeForModule(module.getId(), userId))
                .build();
    }

    private boolean isLanguageFieldsValid(String name, String description) {
        boolean isNameFilled = !isBlank(name);
        boolean isDescriptionFilled = !isBlank(description);
        return isNameFilled == isDescriptionFilled;
    }

    private void validateModuleDTO(ModuleDTO moduleDTO) {
        if (isBlank(moduleDTO.getNameEnglish())) {
            throw new InvalidModuleDataException("English module name cannot be empty");
        }
        if (isBlank(moduleDTO.getDescriptionEnglish())) {
            throw new InvalidModuleDataException("English module description cannot be empty");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameDutch(), moduleDTO.getDescriptionDutch())) {
            throw new InvalidModuleDataException("Both name and description must be filled or both empty for Dutch");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameGerman(), moduleDTO.getDescriptionGerman())) {
            throw new InvalidModuleDataException("Both name and description must be filled or both empty for German");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameFrench(), moduleDTO.getDescriptionFrench())) {
            throw new InvalidModuleDataException("Both name and description must be filled or both empty for French");
        }

        if (moduleDTO.getQuestions() != null) {
            for (QuestionDTO questionDTO : moduleDTO.getQuestions()) {
                if (isBlank(questionDTO.getTextEnglish())) {
                    log.error("English question text cannot be empty for question: {}", questionDTO);
                    throw new InvalidModuleDataException("English question text cannot be empty");
                }
                if (questionDTO.getOptions() != null) {
                    for (OptionDTO optionDTO : questionDTO.getOptions()) {
                        if (isBlank(optionDTO.getTextEnglish())) {
                            log.error("English option text cannot be empty for option: {} in question: {}", optionDTO,
                                    questionDTO);
                            throw new InvalidModuleDataException("English option text cannot be empty");
                        }
                    }
                }
            }
        }
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    private Byte[] toBytes(MultipartFile file) {
        byte[] raw;
        try {
            raw = file.getBytes();
        } catch (java.io.IOException e) {
            throw new FileReadException("Failed to read image file");
        }
        Byte[] boxed = new Byte[raw.length];
        for (int i = 0; i < raw.length; i++) {
            boxed[i] = raw[i];
        }
        return boxed;
    }

}