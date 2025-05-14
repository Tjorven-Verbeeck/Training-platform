import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CertificateService } from '../certificate.service';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { TrainingService } from '../../training/training.service';
import { CommonModule } from '@angular/common';
import { catchError } from 'rxjs';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-mycertificates',
  standalone: true,
  imports: [CommonModule, SharedModule],
  templateUrl: './mycertificates.component.html',
  styleUrls: ['./mycertificates.component.css']
})
export class MycertificatesComponent implements OnInit {
  certificates: {
    trainingId: number,
    lang: string,
    url: SafeResourceUrl,
    trainingName: string
  }[] = [];
  
  showOtherLanguages: { [trainingId: number]: boolean } = {};
  isModalOpen = false;  
  currentCert: any = null;  

  constructor(
    private certificateService: CertificateService,
    private sanitizer: DomSanitizer,
    private trainingService: TrainingService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
  console.log("[DEBUG] ngOnInit started");

  this.certificates = [];

  this.certificateService.getAllCertificates().subscribe({
    next: certs => {
      console.log("[DEBUG] Fetched certs from API:", certs);
      if (!certs || certs.length === 0) {
        console.warn("[DEBUG] No certificates fetched from the API");
      }

      certs.forEach(cert => {
        try {
          const byteCharacters = atob(cert.pdf);
          const byteNumbers = Array.from(byteCharacters, c => c.charCodeAt(0));
          const byteArray = new Uint8Array(byteNumbers);
          const blob = new Blob([byteArray], { type: 'application/pdf' });
          const url = window.URL.createObjectURL(blob);
          const safeUrl = this.sanitizer.bypassSecurityTrustResourceUrl(url);

          this.trainingService.getActiveTrainingById(cert.trainingId).subscribe({
            next: training => {
              console.log(`[DEBUG] Training for ID ${cert.trainingId}:`, training);
              if (training) {
                // Check if certificate already exists before pushing to avoid duplication
                if (!this.certificates.some(existingCert => existingCert.trainingId === cert.trainingId && existingCert.lang === cert.lang)) {
                  this.certificates.push({
                    trainingId: cert.trainingId,
                    lang: cert.lang,
                    url: safeUrl,
                    trainingName: training.name || "Unknown Training"
                  });
                }
              }
              this.cdr.detectChanges();
            },
            error: err => {
              console.error(`[ERROR] Failed to get training ${cert.trainingId}`, err);
            }
          });

        } catch (e) {
          console.error("[ERROR] Failed to decode base64 PDF:", e);
        }
      });
    },
    error: err => {
      console.error("[ERROR] Failed to fetch certificates:", err);
    }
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

  openModal(cert: any) {
    this.isModalOpen = true;
    this.currentCert = cert;
  }

  closeModal() {
    this.isModalOpen = false;
    this.currentCert = null;
  }

  trackByTrainingId(index: number, cert: any) {
    return cert.trainingId;  
  }
  getAllCertificatesForTraining(trainingId: number) {
  return this.certificates.filter(cert => cert.trainingId === trainingId);
}

}
