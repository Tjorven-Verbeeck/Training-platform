package ap.periskal.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.transaction.annotation.Transactional;

import ap.periskal.backend.dto.FaqDTO;
import ap.periskal.backend.model.Faq;
import ap.periskal.backend.repository.FaqRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ap.periskal.backend.service.FaqService;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
class FaqServiceTest {

    private final FaqRepository faqRepository;
    private final FaqService faqService;

    private static final String FAQ_ENGLISH_1 = "Question 1";
    private static final String ANSWER_ENGLISH_1 = "Answer 1";
    private static final String FAQ_ENGLISH_2 = "Question 2";
    private static final String ANSWER_ENGLISH_2 = "Answer 2";

    FaqServiceTest(FaqRepository faqRepository, FaqService faqService) {
        this.faqRepository = faqRepository;
        this.faqService = faqService;
    }

    @BeforeEach
    void setUp() {
        faqRepository.deleteAll();
    }

    // region Retrieve Tests

    @Test
    void givenNoFaqsExist_whenGetAllFaqs_thenReturnEmptyList() {
        List<FaqDTO> result = faqService.getAllFaqs();
        
        assertThat(result).isEmpty();
    }

    @Test
    void givenMultipleFaqsExist_whenGetAllFaqs_thenReturnAllFaqs() {
        faqRepository.saveAll(List.of(
            createTestFaq(FAQ_ENGLISH_1, ANSWER_ENGLISH_1),
            createTestFaq(FAQ_ENGLISH_2, ANSWER_ENGLISH_2)
        ));

        List<FaqDTO> result = faqService.getAllFaqs();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getFaqEnglish()).isEqualTo(FAQ_ENGLISH_1);
        assertThat(result.get(0).getAnswerEnglish()).isEqualTo(ANSWER_ENGLISH_1);
        assertThat(result.get(1).getFaqEnglish()).isEqualTo(FAQ_ENGLISH_2);
    }

    // endregion

    // region Creation Tests

    @Test
    void givenValidFaqData_whenCreateFaq_thenReturnCreatedFaq() {
        FaqDTO dto = FaqDTO.builder()
                .faqEnglish("New Question")
                .answerEnglish("New Answer")
                .faqDutch("Nieuwe Vraag")
                .answerDutch("Nieuw Antwoord")
                .build();

        FaqDTO created = faqService.createFaq(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(faqRepository.count()).isEqualTo(1);
        assertThat(created.getFaqEnglish()).isEqualTo("New Question");
        assertThat(created.getAnswerEnglish()).isEqualTo("New Answer");
        assertThat(created.getFaqDutch()).isEqualTo("Nieuwe Vraag");
    }

    // endregion

    // region Deletion Tests

    @Test
    void givenExistingFaqId_whenDeleteFaq_thenRemoveFaqFromDatabase() {
        Faq faq = faqRepository.save(createTestFaq(FAQ_ENGLISH_1, ANSWER_ENGLISH_1));
        
        faqService.deleteFaq(faq.getId());
        
        assertThat(faqRepository.count()).isZero();
    }

    @Test
    void givenNonExistingFaqId_whenDeleteFaq_thenCompleteSilently() {
        faqService.deleteFaq(999L);
        
        assertThat(faqRepository.count()).isZero();
    }

    // endregion

    // region Update Tests

    @Test
    void givenExistingFaqIdAndValidData_whenUpdateFaq_thenReturnUpdatedFaq() {
        Faq existing = faqRepository.save(createTestFaq("Old Question", "Old Answer"));

        FaqDTO updateDto = FaqDTO.builder()
                .faqEnglish("Updated Question")
                .answerEnglish("Updated Answer")
                .faqDutch("Bijgewerkte Vraag")
                .build();

        FaqDTO updated = faqService.updateFaq(existing.getId(), updateDto);

        assertThat(updated.getId()).isEqualTo(existing.getId());
        assertThat(updated.getFaqEnglish()).isEqualTo("Updated Question");
        assertThat(updated.getAnswerEnglish()).isEqualTo("Updated Answer");
        assertThat(updated.getFaqDutch()).isEqualTo("Bijgewerkte Vraag");
    }

    @Test
    void givenNonExistingFaqId_whenUpdateFaq_thenThrowNotFoundException() {
        FaqDTO updateDto = FaqDTO.builder()
                .faqEnglish("Question")
                .answerEnglish("Answer")
                .build();

        assertThatThrownBy(() -> faqService.updateFaq(999L, updateDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("FAQ not found");
    }

    // endregion

    // region Helper methods

    private Faq createTestFaq(String question, String answer) {
        return Faq.builder()
                .faqEnglish(question)
                .answerEnglish(answer)
                .faqDutch("Dutch " + question)
                .answerDutch("Dutch " + answer)
                .faqFrench("French " + question)
                .answerFrench("French " + answer)
                .faqGerman("German " + question)
                .answerGerman("German " + answer)
                .build();
    }
}
