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
public class Training {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    @Builder.Default
    private Boolean active = false;

    @Column
    private String nameEnglish;

    @Lob
    @Column
    private String descriptionEnglish;

    @Column
    @Builder.Default
    private String bannerPathEnglish = null;

    @Column
    private String nameGerman;

    @Lob
    @Column
    private String descriptionGerman;

    @Column
    @Builder.Default
    private String bannerPathGerman = null;

    @Column
    private String nameFrench;

    @Lob
    @Column
    private String descriptionFrench;

    @Column
    @Builder.Default
    private String bannerPathFrench = null;

    @Column
    private String nameDutch;

    @Lob
    @Column
    private String descriptionDutch;

    @Column
    @Builder.Default
    private String bannerPathDutch = null;

    @OneToMany(mappedBy = "training", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Module> modules;
}
