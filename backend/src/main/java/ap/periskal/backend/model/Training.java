package ap.periskal.backend.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
    private long id;

    @Column
    @Builder.Default
    private Boolean active = false;

    @Column
    private String name;

    @Column
    private String description;

    @Column
    @Builder.Default
    private String bannerPath = null;

    public Training(String name, String description) {
        this.name = name;
        this.description = description;
    }

    @OneToMany(mappedBy = "training", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Module> modules;
}
