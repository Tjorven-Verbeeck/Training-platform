import { NgClass } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { ComponentDTO } from '../../types';
import { ComponentService } from '../component.service';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-componentcreation',
  standalone: true,
  imports: [NgClass, SharedModule, RouterModule],
  templateUrl: './componentcreation.component.html',
  styleUrl: './componentcreation.component.css'
})

export class ComponentcreationComponent {
    steps: string[] = ["BASIC_SETUP", "PREVIEW"]
    currentStep: number = 1
    component : ComponentDTO = {} as ComponentDTO
    saveMessage?: string
    isSuccess?: boolean
    loading: boolean = false;
    selectedFile: File | null = null;
    selectedImage: File | null = null;
    selectedVideo: File | null = null;
    previewUrl?: string;
  
    constructor(private service: ComponentService, private router: Router){}

    setStep(step: number){
      this.currentStep = step
    }

    onImageFileSelected(event: any): void {
      this.selectedVideo = null;
      this.selectedFile = event.target.files[0];
      this.selectedImage = this.selectedFile;
      this.generatePreview(this.selectedFile);
    }
    onVideoFileSelected(event: any): void {
      this.selectedImage = null;
      this.selectedFile = event.target.files[0];
      this.selectedVideo = this.selectedFile;
      this.generatePreview(this.selectedFile);
    }
  
    toggleActive(event: any): void {
      this.component.active = event.target.checked;
    }
  
    saveComponentMedia(){  
      this.loading = true
      this.saveMessage = undefined

      var formData;
      if (this.selectedFile) {
        formData = new FormData();
        if (this.selectedImage) {
          formData.append('imageFile', this.selectedImage);
        }
        else if (this.selectedVideo) {
          formData.append('videoFile', this.selectedVideo);
        }
      }

      if (formData) {
        this.service.saveComponentMedia(formData)
        .then((response)=>{
          if (response.imagePath || response.videoPath) {
            
            this.component.imagePath = response.imagePath;
            this.component.videoPath = response.videoPath;

            this.isSuccess = true;
            this.saveMessage = "MEDIA_UPLOAD_SUCCESS"

          } else {
            throw new Error("No media path returned")
          }
        })
        .catch(()=> {
          this.isSuccess = false
          this.saveMessage = "MEDIA_UPLOAD_FAILURE"
        })
        .finally(()=>{
          this.loading = false;
          setTimeout(()=> this.saveMessage = undefined, 3000)
        })
      }
      
      this.service.addComponent(this.component)
      setTimeout(()=> this.router.navigate(['/admin/module-creation']), 1000)
    }
    
    generatePreview(file: File|null): void {
      if (file) {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => {
          this.previewUrl = reader.result as string;
        };
      }
    }
}
