package ap.periskal.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "certificate")
public class Certificate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(name = "pdf_file_English", columnDefinition = "LONGBLOB")
    private byte[] pdfFileEnglish;

    @Lob
    @Column(name = "pdf_file_French", columnDefinition = "LONGBLOB")
    private byte[] pdfFileFrench;

    @Lob
    @Column(name = "pdf_file_Dutch", columnDefinition = "LONGBLOB")
    private byte[] pdfFileDutch;

    @Lob
    @Column(name = "pdf_file_German", columnDefinition = "LONGBLOB")
    private byte[] pdfFileGerman;
    @Column
    private String userId;

    @Column
    private Long trainingId;

}
