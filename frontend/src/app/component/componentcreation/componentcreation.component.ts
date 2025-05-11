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
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;

  component: ComponentDTO = {} as ComponentDTO;
  imagePreviewUrls: { [key: string]: string } = {};
  videoPreviewUrls: { [key: string]: string } = {};
  moduleId?: number | null;
  trainingId?: number | null;
  userData: any = [];
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage: string = 'English';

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
      switch (this.currentLanguage) {
        case 'English':
          this.component.imageEnglish = file;
          this.component.videoEnglish = undefined;
          break;
        case 'Dutch':
          this.component.imageDutch = file;
          this.component.videoDutch = undefined;
          break;
        case 'German':
          this.component.imageGerman = file;
          this.component.videoGerman = undefined;
          break;
        case 'French':
          this.component.imageFrench = file;
          this.component.videoFrench = undefined;
          break;
      }
      this.generatePreview(file, this.currentLanguage, 'image');
      event.target.value = '';
    }
  }

  onVideoFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      switch (this.currentLanguage) {
        case 'English':
          this.component.videoEnglish = file;
          this.component.imageEnglish = undefined;
          break;
        case 'Dutch':
          this.component.videoDutch = file;
          this.component.imageDutch = undefined;
          break;
        case 'German':
          this.component.videoGerman = file;
          this.component.imageGerman = undefined;
          break;
        case 'French':
          this.component.videoFrench = file;
          this.component.imageFrench = undefined;
          break;
      }
      this.generatePreview(file, this.currentLanguage, 'video');
      event.target.value = '';
    }
  }

  saveComponentData(): void {
    const moduleExists = !!this.moduleId && this.moduleId !== -1;
    this.loading = true;
    this.saveMessage = undefined;

    if (moduleExists) {
      const formData = new FormData();
      this.component.moduleId = this.moduleId!;
      formData.append('component', new Blob([JSON.stringify(this.component)], { type: 'application/json' }));

      this.languages.forEach((lang) => {
        const imageField = `image${lang}` as keyof ComponentDTO;
        const videoField = `video${lang}` as keyof ComponentDTO;
        if (this.component[imageField]) {
          formData.append(`imageFile${lang}`, this.component[imageField] as File);
        }
        if (this.component[videoField]) {
          formData.append(`videoFile${lang}`, this.component[videoField] as File);
        }
      });

      this.service.createComponent(formData)
        .then(() => {
          this.isSuccess = true;
          this.saveMessage = 'COMPONENT_CREATE_SUCCESS';
          setTimeout(() => {
            this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-module/${this.trainingId}`]);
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
    } else {
      this.service.addComponent(this.component);
      this.isSuccess = true;
      this.saveMessage = 'COMPONENT_STORED_SUCCESS';
      setTimeout(() => {
        if (this.trainingId) {
          this.router.navigate([`/${this.userData.role?.toLowerCase()}/module-creation/${this.trainingId}`]);
        } else {
          this.router.navigate([`/${this.userData.role?.toLowerCase()}/module-creation`]);
        }
      }, 1000);
      this.loading = false;
      setTimeout(() => (this.saveMessage = undefined), 3000);
    }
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
      fileInputs.forEach((input) => (input.value = ''));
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