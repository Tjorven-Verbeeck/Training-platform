import { NgClass } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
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

    userData: any = [];
  
    constructor(private service: ComponentService, private router: Router, private authService: AuthService){}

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
  
    saveComponent(){  
      this.loading = true
      this.saveMessage = undefined

      const formData = new FormData();
      formData.append('component', new Blob([JSON.stringify(this.component)], {type: 'application/json'}))
      if (this.selectedFile) {
        if (this.selectedImage) {
          formData.append('imageFile', this.selectedImage);
        }
        else if (this.selectedVideo) {
          formData.append('videoFile', this.selectedVideo);
        }
      }
  
      this.service.saveComponent(formData)
        .then((addedComponent)=>{
          this.component.imagePath = addedComponent.imagePath;
          this.component.videoPath = addedComponent.videoPath;
          this.selectedImage = null;
          this.selectedVideo = null;
          this.component = {} as ComponentDTO
          this.isSuccess = true
          this.saveMessage = "COMPONENT_CREATE_SUCCESS"
        })
        .catch(()=> {
          this.isSuccess = false
          this.saveMessage = "COMPONENT_CREATE_FAILURE"
        })
        .finally(()=>{
          this.loading = false;
          setTimeout(()=> this.saveMessage = undefined, 3000)
        })

      this.service.addComponent(this.component)
      setTimeout(()=> this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/module-creation']), 1000)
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
