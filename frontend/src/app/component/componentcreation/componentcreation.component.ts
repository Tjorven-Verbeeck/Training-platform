import { NgClass } from '@angular/common';
import { Component } from '@angular/core';
import { Router, RouterModule, ActivatedRoute } from '@angular/router';
import { ComponentDTO } from '../../types';
import { ComponentService } from '../component.service';
import { SharedModule } from '../../../shared/shared.module';
import { AuthService } from '../../auth/auth.service';
import { LanguageselectbuttonsComponent } from "../../sharedui/languageselectbuttons/languageselectbuttons.component";
import { LanguageService } from '../../language.service';

@Component({
  selector: 'app-componentcreation',
  standalone: true,
  imports: [NgClass, SharedModule, RouterModule, LanguageselectbuttonsComponent],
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
  componentImages: { [key: string]: File | null } = {};
  componentVideos: { [key: string]: File | null } = {};

  constructor(
    private service: ComponentService,
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService,
    private languageService: LanguageService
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
    this.languageService.setLanguage("English");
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
      this.componentImages[this.getCurrentLanguage()] = file; 
      this.componentVideos[this.getCurrentLanguage()] = null; 
      if(this.getCurrentLanguage() == "English"){
          this.componentVideos["English"] = null
          this.componentVideos["French"] = null
          this.componentVideos["Dutch"] = null
          this.componentVideos["German"] = null
        this.videoPreviewUrls["English"] = "";
        this.videoPreviewUrls["French"] = "";
        this.videoPreviewUrls["Dutch"] = "";
        this.videoPreviewUrls["German"] = "";
      }
      this.generatePreview(file, this.getCurrentLanguage(), 'image');

      event.target.value = '';
    }
  }

  onVideoFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.componentVideos[this.getCurrentLanguage()] = file;
      this.componentImages[this.getCurrentLanguage()] = null;
      this.generatePreview(file, this.getCurrentLanguage(), 'video');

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

      Object.keys(this.componentImages).forEach((lang) => {
        if (this.componentImages[lang]) {
          formData.append(`componentImages${lang}`, this.componentImages[lang]!);
        }
      });
      Object.keys(this.componentVideos).forEach((lang) => {
        if (this.componentVideos[lang]) {
          formData.append(`componentVideos${lang}`, this.componentVideos[lang]!);
        }
      });

      this.service.createComponent(formData)
        .then(() => {
          this.isSuccess = true;
          this.saveMessage = 'COMPONENT_CREATE_SUCCESS';
          setTimeout(() => {
            this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-module/${this.moduleId}`]);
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
      this.saveMessage = 'COMPONENT_CREATE_SUCCESS';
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

  isLanguageFilled(lang: string): boolean {
    const textField = this.component[this.getLanguageField('text', lang)];
    return !!textField;
  }

  getLanguageField(fieldName: string, language?: string): string {
    const langKey = (language || this.getCurrentLanguage()).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }

  getCurrentLanguage() {
    return this.languageService.currentLanguage
  }

  deleteImage(): void {
    this.imagePreviewUrls[this.getCurrentLanguage()] = '';

    this.componentImages[this.getCurrentLanguage()] = null;

    const fileInput = document.querySelector(`input[type="file"]#fileInput`) as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }

  deleteVideo(): void {
    this.videoPreviewUrls[this.getCurrentLanguage()] = '';

    this.componentVideos[this.getCurrentLanguage()] = null;

    const fileInput = document.querySelector(`input[type="file"]#fileInputVideo`) as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }
}
