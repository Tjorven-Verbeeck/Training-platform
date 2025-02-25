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

    public long getId() {
        return id;
    };

    public String getName() {
        return name;
    };

    public String getDescription() {
        return description;
    };

    public String getBannerPath() {
        return bannerPath;
    };

    public void setId(long id) {
        this.id = id;
    };

    public void setName(String name) {
        this.name = name;
    };

    public void setDescription(String description) {
        this.description = description;
    };

    public void setBannerPath(String bannerPath) {
        this.bannerPath = bannerPath;
    };

}
