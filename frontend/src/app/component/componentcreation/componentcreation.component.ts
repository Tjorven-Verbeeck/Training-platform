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
  imagePreviewUrls: { [key: string]: string } = {};
  videoPreviewUrls: { [key: string]: string } = {};
  moduleId?: number | null;
  trainingId?: number | null;
  userData: any = [];
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage: string = 'English';
  componentImages: { [key: string]: File | null } = {};
  componentVideos: { [key: string]: File | null } = {};

  constructor(
    private service: ComponentService,
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService
  ) {
    this.route.paramMap.subscribe((params) => {
      const trainingId = params.get('trainingId');
      this.trainingId = trainingId ? +trainingId : null;
      const moduleId = params.get('moduleId');
      this.moduleId = moduleId ? +moduleId : null;
    });
    console.log('Module ID:', this.moduleId);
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

  toggleActive(event: any): void {
    this.component.active = event.target.checked;
  }

  onImageFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.componentImages[this.currentLanguage] = file;
      this.componentVideos[this.currentLanguage] = null;
      this.generatePreview(file, this.currentLanguage, 'image');
      event.target.value = '';
    }
  }

  onVideoFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.componentVideos[this.currentLanguage] = file;
      this.componentImages[this.currentLanguage] = null;
      this.generatePreview(file, this.currentLanguage, 'video');

      event.target.value = '';
    }
  }

  saveComponentData(): void {
    const moduleExists = !!this.moduleId && this.moduleId != -1;
    this.loading = true;
    this.saveMessage = undefined;

    const formData = new FormData();

    this.component.moduleId = this.moduleId!;
    formData.append('component', new Blob([JSON.stringify(this.component)], { type: 'application/json' }));

    Object.keys(this.componentImages).forEach((lang) => {
      if (this.componentImages[lang]) {
        formData.append(`imageFile${lang}`, this.componentImages[lang]!);
      }
    });
    Object.keys(this.componentVideos).forEach((lang) => {
      if (this.componentVideos[lang]) {
        formData.append(`videoFile${lang}`, this.componentVideos[lang]!);
      }
    });

    const savePromise = !moduleExists
      ? this.service.saveComponentMedia(formData)
      : this.service.createComponent(formData)

    savePromise
      .then((response) => {
        if (response.imageEnglish || response.videoPathEnglish || response.videoPathDutch || response.imageDutch || response.videoPathGerman || response.imageGerman || response.videoPathFrench || response.imageFrench || (!this.selectedImage && !this.selectedVideo)) {
          this.component.imageEnglish = response.imageEnglish;
          this.component.videoPathEnglish = response.videoPathEnglish;
          this.component.imageDutch = response.imageDutch;
          this.component.videoPathDutch = response.videoPathDutch;
          this.component.imageGerman = response.imageGerman;
          this.component.videoPathGerman = response.videoPathGerman;
          this.component.imageFrench = response.imageFrench;
          this.component.videoPathFrench = response.videoPathFrench;
          this.isSuccess = true;
          this.saveMessage = "MEDIA_UPLOAD_SUCCESS";
        }
        setTimeout(() => {
          if (this.trainingId && moduleExists) {
            this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/edit-module/' + this.trainingId]);
          } else if (this.trainingId && !moduleExists) {
            this.service.addComponent(this.component);
            this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/module-creation/' + this.trainingId]);
          } else {
            this.service.addComponent(this.component);
            this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/module-creation']);
          }
        }, 1000);
      })

      .catch(() => {
        this.isSuccess = false;
        this.saveMessage = 'COMPONENT_CREATE_FAILURE';
      })
      .finally(() => {
        this.loading = false;
        setTimeout(() => (this.saveMessage = undefined), 3000);
      });
  }


  generatePreview(file: File | null, language: string, type: 'image' | 'video'): void {
    if (file) {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => {
        if (type === 'image') {
          this.imagePreviewUrls[language] = reader.result as string;
        } else if (type === 'video') {
          this.videoPreviewUrls[language] = reader.result as string;
        }
      };
    } else {
      if (type === 'image') {
        this.imagePreviewUrls[language] = '';
      } else {
        this.videoPreviewUrls[language] = '';
      }
    }
  }

  setLanguage(language: string): void {
    this.currentLanguage = language;

    setTimeout(() => {
      const fileInputs = document.querySelectorAll('input[type="file"]') as NodeListOf<HTMLInputElement>;
      fileInputs.forEach(input => input.value = '');
    }, 0);
  }

  isLanguageFilled(lang: string): boolean {
    const textField = this.component[this.getLanguageField('text', lang)];
    return !!textField;
  }

  getLanguageField(fieldName: string, language?: string): string {
    return `${fieldName}${language || this.currentLanguage}`;
  }
}
