package ap.periskal.backend.model;

import java.util.List;
import java.util.ArrayList;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String textEnglish;

    @Column
    private String textGerman;

    @Column
    private String textFrench;

    @Column
    private String textDutch;

    @Lob
    @Column(name = "picture_english", columnDefinition = "LONGBLOB")
    private Byte[] pictureEnglish;

    @Lob
    @Column(name = "picture_german", columnDefinition = "LONGBLOB")
    private Byte[] pictureGerman;

    @Lob
    @Column(name = "picture_french", columnDefinition = "LONGBLOB")
    private Byte[] pictureFrench;

    @Lob
    @Column(name = "picture_dutch", columnDefinition = "LONGBLOB")
    private Byte[] pictureDutch;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Option> options = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "module_id")
    private Module module;

    @ManyToMany(mappedBy = "questions")
    private List<Exam> exams;
}
