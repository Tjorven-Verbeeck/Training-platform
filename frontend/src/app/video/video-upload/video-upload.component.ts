import { Component } from '@angular/core';
import { HttpClient, HttpHeaders, HttpEventType, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VideoService } from '../video.service';

@Component({
  selector: 'app-video-upload',
  templateUrl: './video-upload.component.html',
  styleUrls: ['./video-upload.component.css']
})

export class VideoUploadComponent {
  selectedFile: File | null = null;
  uploadProgress: number = 0;
  uploadSuccess: boolean = false;

  constructor(private videoService: VideoService) {}

  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0];
  }

  uploadVideo(): void {
    if (this.selectedFile) {
      this.videoService.uploadVideo(this.selectedFile).subscribe(
        (event: any) => {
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
