import { Component } from '@angular/core';
import { CertificateService } from '../certificate.service';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';

@Component({
  selector: 'app-mycertificates',
  standalone: true,
  imports: [],
  templateUrl: './mycertificates.component.html',
  styleUrl: './mycertificates.component.css'
})
export class MycertificatesComponent {
    certificates: { trainingId: number, lang: string, url: SafeResourceUrl }[] = [];
  constructor(private certificateService: CertificateService, private sanitizer: DomSanitizer){

  }
  
  ngOnInit() {
    this.certificateService.getAllCertificates().subscribe(certs => {
      this.certificates = certs.map(cert => {
        const byteCharacters = atob(cert.pdf);
        const byteNumbers = new Array(byteCharacters.length);
        for (let i = 0; i < byteCharacters.length; i++) {
          byteNumbers[i] = byteCharacters.charCodeAt(i);
        }
        const byteArray = new Uint8Array(byteNumbers);
        const blob = new Blob([byteArray], { type: 'application/pdf' });

        const url = window.URL.createObjectURL(blob);
        const safeUrl = this.sanitizer.bypassSecurityTrustResourceUrl(url);

        return { trainingId: cert.trainingId, lang: cert.lang, url: safeUrl };
      });
    });
  }
}
