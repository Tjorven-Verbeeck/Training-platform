import { Component, OnInit } from '@angular/core';
import { CertificateService } from '../certificate.service';
import { certificateTemplate } from '../../types';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-upload',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './upload.component.html',
  styleUrls: ['./upload.component.css']
})
export class UploadComponent implements OnInit {
  certificate: certificateTemplate = { pdfFile: null };
  showCertificate: certificateTemplate = { pdfFile: null };
  safePdfUrl: SafeResourceUrl | null = null;
  selectedPdfUrl: SafeResourceUrl | null = null;



  constructor(
    private certificateService: CertificateService,
    private sanitizer: DomSanitizer
  ) {}
  ngOnInit(): void {
    this.certificateService.getCertificateTemplate().subscribe((pdfBlob) => {
      this.showCertificate.pdfFile = pdfBlob;
      this.createSafeUrl(pdfBlob);
    });
  }
  

 
private createSafeUrl(pdfFile: number[] | Blob): void {
    let blob: Blob;

    if (Array.isArray(pdfFile)) {
      const uint8Array = new Uint8Array(pdfFile);
      blob = new Blob([uint8Array], { type: 'application/pdf' });
    } else {
      blob = pdfFile;
    }

    const objectUrl = URL.createObjectURL(blob);
    this.safePdfUrl = this.sanitizer.bypassSecurityTrustResourceUrl(objectUrl);
  }


  updateCertificate(): void {
    const file = this.certificate.pdfFile;
    if (file) {
      const formData = new FormData();
      formData.append('pdf', file, 'certificate.pdf');
  
      this.certificateService.UploadCertificateTemplate(formData).subscribe(p=>{
        this.certificateService.getCertificateTemplate().subscribe((pdfBlob) => {
          this.showCertificate.pdfFile = pdfBlob;
          this.createSafeUrl(pdfBlob);
        });
      }

        
      );
      
    }
  }
  
  

uploadCertificate(event: any): void {
  const file = event.target.files[0];
  if (!file) return;

  this.certificate.pdfFile = file;
  const objectUrl = URL.createObjectURL(file);
  this.selectedPdfUrl = this.sanitizer.bypassSecurityTrustResourceUrl(objectUrl);
}




}
