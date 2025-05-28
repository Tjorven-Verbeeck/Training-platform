package ap.periskal.backend.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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
@Table(name = "training")
public class Training {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    @Builder.Default
    private Boolean active = false;

    @Lob
    @Column(name = "banner_image", columnDefinition = "MEDIUMBLOB")
    private byte[] bannerImage;

    @Column
    private String nameEnglish;

    @Lob
    @Column
    private String descriptionEnglish;

    @Column
    private String nameGerman;

    @Lob
    @Column
    private String descriptionGerman;

    @Column
    private String nameFrench;

    @Lob
    @Column
    private String descriptionFrench;

    @Column
    private String nameDutch;

    @Lob
    @Column
    private String descriptionDutch;

    @Column
    private String product;

    @Column
    private Long examDuration;

    @Column
    private Long minimumExamScore;

    @Column
    private Long examPrice;

    @Column
    @Builder.Default
    private boolean examActive = false;

    @OneToMany(mappedBy = "training", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Module> modules;
}
