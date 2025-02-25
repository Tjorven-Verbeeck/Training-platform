package ap.periskal.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Training {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column
    private String name;

    @Column
    private String description;

    @Column
    private String bannerPath;

    public Training(String name, String description, String bannerPath) {
        this.name = name;
        this.description = description;
        this.bannerPath = bannerPath;
    }

    long getId() {
        return id;
    };

    String getName() {
        return name;
    };

    String getDescription() {
        return description;
    };

    String getBannerPath() {
        return bannerPath;
    };

    void setId(long id) {
        this.id = id;
    };

    void setName(String name) {
        this.name = name;
    };

    void setDescription(String description) {
        this.description = description;
    };

    void setImagePath(String bannerPath) {
        this.bannerPath = bannerPath;
    };

}
