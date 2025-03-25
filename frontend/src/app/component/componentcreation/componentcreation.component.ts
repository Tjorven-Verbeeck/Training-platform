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
  styleUrls: ['./componentcreation.component.css'],
})
export class ComponentcreationComponent {
  steps: string[] = ['BASIC_SETUP', 'PREVIEW'];
  currentStep: number = 1;
  component: ComponentDTO = {} as ComponentDTO;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  selectedFile: File | null = null;
  selectedImage: File | null = null;
  selectedVideo: File | null = null;
  previewUrl?: string;
  moduleId?: number;
  trainingId?: number;
  userData: any = [];
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';

  constructor(
    private service: ComponentService,
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService
  ) {
    this.route.queryParams.subscribe((params) => {
      this.moduleId = +params['moduleId'];
      this.trainingId = +params['trainingId'];
    });
  }

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  setStep(step: number) {
    this.currentStep = step;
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
  
    // If it's not a media save, we append the component data as JSON
    if (!isMediaSave) {
      this.component.moduleId = this.moduleId!;
      formData.append('component', new Blob([JSON.stringify(this.component)], { type: 'application/json' }));
    }
  
    // Add media files only if they are selected for the current language
    if (this.selectedImage) {
      formData.append(`imageFile${this.currentLanguage}`, this.selectedImage);
    }
    if (this.selectedVideo) {
      formData.append(`videoFile${this.currentLanguage}`, this.selectedVideo);
    }
  
    // Make the API call to save the component or media
    const savePromise = isMediaSave
      ? this.service.saveComponentMedia(formData)
      : this.service.createComponent(formData);
  
    savePromise
      .then((response: any) => {
        console.log('Server response:', response);  // Log the full response
  
        // Dynamically set the properties based on the current language
        const imagePathKey = `imagePath${this.currentLanguage}`;
        const videoPathKey = `videoPath${this.currentLanguage}`;
  
        // Type assertion to avoid TypeScript errors
        this.component[imagePathKey] = response.imagePath;
        this.component[videoPathKey] = response.videoPath;
  
        this.isSuccess = true;
        this.saveMessage = 'MEDIA_UPLOAD_SUCCESS';
        setTimeout(() => {
          if (this.trainingId) {
            this.router.navigate(['/administrator/module-creation'], { queryParams: { trainingId: this.trainingId } });
          } else {
            this.router.navigate(['/administrator/module-creation']); 
          }
        }, 1000);
      })
      .catch((error) => {
        console.error('Error saving component data:', error);
        this.isSuccess = false;
        this.saveMessage = isMediaSave ? 'MEDIA_UPLOAD_FAILURE' : 'COMPONENT_CREATE_FAILURE';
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
  
  
  

  generatePreview(file: File | null): void {
    if (file) {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => {
        this.previewUrl = reader.result as string;
      };
    }
  }

  setLanguage(language: string) {
    this.currentLanguage = language;
  }

  isLanguageFilled(lang: string): boolean {
    const textField = this.component[this.getLanguageField('text', lang)];
    return !!textField;
  }

  getLanguageField(fieldName: string, language?: string): string {
    const langKey = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }
}
