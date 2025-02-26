import { Component } from '@angular/core';
import { HttpClient, HttpHeaders, HttpEventType, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-video-upload',
  templateUrl: './video-upload.component.html',
  styleUrls: ['./video-upload.component.css']
})
export class VideoUploadComponent {
  selectedFile: File | null = null;
  uploadProgress: number = 0;
  uploadSuccess: boolean = false;

  constructor(private http: HttpClient) {}
  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0];
  }

  uploadVideo(): void {
    if (this.selectedFile) {
      const formData = new FormData();
      formData.append('video', this.selectedFile, this.selectedFile.name);

      this.http.post('http://localhost:8080/api/videos/upload', formData, {
        headers: new HttpHeaders(),
        observe: 'events',
        reportProgress: true
      }).subscribe(
        (event: HttpEvent<any>) => {
          switch (event.type) {
            case HttpEventType.UploadProgress:
              if (event.total) {
                this.uploadProgress = Math.round(100 * (event.loaded / event.total));
              }
              break;
            case HttpEventType.Response:
              console.log('Upload complete');
              this.uploadSuccess = true;
              break;
          }
        },
        (error) => {
          console.error('Upload failed:', error);
          alert('Upload failed!');
        }
      );
    }
  }
}
