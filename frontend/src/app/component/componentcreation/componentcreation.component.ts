import { NgClass } from '@angular/common';
import { Component } from '@angular/core';
import { Router, RouterModule, ActivatedRoute } from '@angular/router';
import { ComponentDTO } from '../../types';
import { ComponentService } from '../component.service';
import { SharedModule } from '../../../shared/shared.module';
import { AuthService } from '../../auth/auth.service';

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
    moduleId?: number;
    trainingId?: number;
    userData: any = [];
  
    constructor(private service: ComponentService, private router: Router, private route: ActivatedRoute, private authService: AuthService) {
      this.route.queryParams.subscribe(params => {
        this.moduleId = +params['moduleId'];
        this.trainingId = +params['trainingId'];
      });
    }

    async ngOnInit(){
      try {
        this.userData = await this.authService.getUserData();
      } catch (error) {
        console.error('Error fetching user data:', error);
        this.userData = null;
      }
    }
    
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
  
    saveComponentData(): void {
      const isMediaSave = !this.moduleId;
    
      this.loading = true;
      this.saveMessage = undefined;
    
      const formData = new FormData();
      if (!isMediaSave) {
          this.component.moduleId = this.moduleId!;
          formData.append('component', new Blob([JSON.stringify(this.component)], {type: 'application/json'}))
      }
      if (this.selectedImage) {
        formData.append('imageFile', this.selectedImage);
      }
      if (this.selectedVideo) {
        formData.append('videoFile', this.selectedVideo);
      }
    
      const savePromise = isMediaSave
        ? this.service.saveComponentMedia(formData)
        : this.service.createComponent(formData);
    
      savePromise
        .then(response => {
          if (isMediaSave) {
            // Adjust logic to handle cases where no media is provided
            if (response.imagePath || response.videoPath || (!this.selectedImage && !this.selectedVideo)) {
              this.component.imagePath = response.imagePath;
              this.component.videoPath = response.videoPath;
              this.isSuccess = true;
              this.saveMessage = "MEDIA_UPLOAD_SUCCESS";
            } else {
              throw new Error("No media path returned");
            }
          } else {
            this.isSuccess = true;
            this.saveMessage = "COMPONENT_CREATE_SUCCESS";
            setTimeout(() => {
              if (this.trainingId) {
                this.router.navigate(['/admin/module-creation'], { queryParams: { trainingId: this.trainingId } });
              } else {
                this.router.navigate(['/admin/module-creation']);
              }
            }, 1000);
          }
        })
        .catch(() => {
          this.isSuccess = false;
          this.saveMessage = isMediaSave ? "MEDIA_UPLOAD_FAILURE" : "COMPONENT_CREATE_FAILURE";
        })
        .finally(() => {
          this.loading = false;
          setTimeout(() => (this.saveMessage = undefined), 3000);
        });
    
      if (isMediaSave) {
        this.service.addComponent(this.component);
        setTimeout(() => {
          if (this.trainingId) {
            this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/module-creation'], { queryParams: { trainingId: this.trainingId } })
          } else {
            this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/module-creation'])
          }
        }, 1000);
      }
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
