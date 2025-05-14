import { Component } from '@angular/core';
import { CertificateService } from '../certificate.service';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { TrainingService } from '../../training/training.service';

@Component({
  selector: 'app-mycertificates',
  standalone: true,
  imports: [],
  templateUrl: './mycertificates.component.html',
  styleUrls: ['./mycertificates.component.css']
})
export class MycertificatesComponent {
  certificates: {
    trainingId: number,
    lang: string,
    url: SafeResourceUrl,
    trainingName: string
  }[] = [];

  showOtherLanguages: { [trainingId: number]: boolean } = {};
  isLoading: boolean = true;

  constructor(
    private certificateService: CertificateService,
    private sanitizer: DomSanitizer,
    private trainingService: TrainingService
  ) {}

  ngOnInit() {
    this.certificateService.getAllCertificates().subscribe(certs => {
      console.log("[DEBUG] Raw certificates from API:", certs);

      const certificatePromises = certs.map(cert => {
        try {
          const byteCharacters = atob(cert.pdf);
          const byteNumbers = Array.from(byteCharacters, c => c.charCodeAt(0));
          const byteArray = new Uint8Array(byteNumbers);
          const blob = new Blob([byteArray], { type: 'application/pdf' });
          const url = window.URL.createObjectURL(blob);
          const safeUrl = this.sanitizer.bypassSecurityTrustResourceUrl(url);

          return this.trainingService.getActiveTrainingById(cert.trainingId).toPromise()
            .then(training => {
              if (!training) {
                console.warn(`No training found for ID ${cert.trainingId}`);
              }

              return {
                trainingId: cert.trainingId,
                lang: cert.lang,
                url: safeUrl,
                trainingName: training?.name || "Unknown Training"
              };
            })
            .catch(err => {
              console.error(`Failed to fetch training for trainingId ${cert.trainingId}`, err);
              return null;
            });
        } catch (e) {
          console.error("Failed to decode or process PDF:", e);
          return Promise.resolve(null);
        }
      });

      Promise.all(certificatePromises)
        .then(certificates => {
          this.certificates = certificates.filter(cert => cert !== null) as typeof this.certificates;
          console.log("[DEBUG] Resolved certificates:", this.certificates);
          this.isLoading = false;
        })
        .catch(error => {
          console.error('Error resolving certificates:', error);
          this.isLoading = false;
        });
    }, error => {
      console.error('Error fetching certificates:', error);
      this.isLoading = false;
    });
  }

  toggleOtherLanguages(trainingId: number) {
    this.showOtherLanguages[trainingId] = !this.showOtherLanguages[trainingId];
  }

  getOtherCertificates(trainingId: number) {
    return this.certificates.filter(cert => cert.trainingId === trainingId && cert.lang !== 'en');
  }

  getEnglishCertificates() {
    return this.certificates?.filter(c => c.lang === 'en') || [];
  }

  hasEnglishCertificates(): boolean {
    return this.getEnglishCertificates().length > 0;
  }
}
