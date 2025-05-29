package ap.periskal.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "faq")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Faq {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String question;

    @Column(nullable = false, length = 1000)
    private String answer;

    @Column
    private String language;
    
    @Column(nullable = false, length = 1000)
    private String faqEnglish;

    @Column(nullable = false, length = 1000)
    private String answerEnglish;

    @Column(length = 1000)
    private String faqDutch;

    @Column(length = 1000)
    private String answerDutch;

    @Column(length = 1000)
    private String faqFrench;

    @Column(length = 1000)
    private String answerFrench;

    @Column(length = 1000)
    private String faqGerman;

    @Column(length = 1000)
    private String answerGerman;
}
