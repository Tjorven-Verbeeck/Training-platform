package ap.periskal.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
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
public class Component {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    @Builder.Default
    private Boolean active = false;

    @Column
    @Builder.Default
    private String videoPathEnglish = null;

    @Lob
    @Column(name = "image_english", columnDefinition = "MEDIUMBLOB")
    @Builder.Default
    private byte[] imageEnglish = null;

    @Lob
    @Column(columnDefinition = "text")
    @Builder.Default
    private String textEnglish = null;

    @Column
    @Builder.Default
    private String videoPathDutch = null;

    @Lob
    @Column(name = "image_dutch", columnDefinition = "MEDIUMBLOB")
    @Builder.Default
    private byte[] imageDutch = null;

    @Lob
    @Column
    @Builder.Default
    private String textDutch = null;

    @Column
    @Builder.Default
    private String videoPathGerman = null;

    @Lob
    @Column(name = "image_german", columnDefinition = "MEDIUMBLOB")
    @Builder.Default
    private byte[] imageGerman = null;

    @Lob
    @Column
    @Builder.Default
    private String textGerman = null;
    @Column
    @Builder.Default
    private String videoPathFrench = null;

    @Lob
    @Column(name = "image_french", columnDefinition = "MEDIUMBLOB")
    @Builder.Default
    private byte[] imageFrench = null;

    @Lob
    @Column
    @Builder.Default
    private String textFrench = null;

    @ManyToOne
    @JoinColumn(name = "module_id")
    @JsonBackReference
    private Module module;
}