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
      this.component.mediaType = "image/jpeg"
      this.generatePreview(file, this.currentLanguage, 'image');


      event.target.value = '';
    }
  }

  onVideoFileSelected(event: any): void {
    const file = event.target.files[0];
    this.component.mediaType = "video/mp4"
    this.generatePreview(file, this.currentLanguage, 'video');
    console.log(this.videoPreviewUrls[this.currentLanguage])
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

      this.languageService.languages.forEach((lang) => {
        const imageField = `image${lang}` as keyof ComponentDTO;
        const videoField = `video${lang}` as keyof ComponentDTO;
        formData.append(`componentImages${lang}`, this.component[imageField] ? this.component[imageField] as File : new Blob([]));
        formData.append(`videoFile${lang}`, this.component[videoField] ? this.component[videoField] as File : new Blob([]));
})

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
        const base64 = reader.result as string;
        if (type === 'image') {
          this.imagePreviewUrls[language] = reader.result as string;
        } else if (type === 'video') {
          this.videoPreviewUrls[language] = reader.result as string;
        }

        switch (language) {
        case 'English':
          this.component[`base64MediaEnglish`] = base64;
          break;
        case 'Dutch':
          this.component[`base64MediaDutch`] = base64;
          break;
        case 'German':
          this.component[`base64MediaGerman`] = base64;
          break;
        case 'French':
          this.component[`base64MediaFrench`] = base64;
          break;
      }
      };
    } else {
      if (type === 'image') {
        this.imagePreviewUrls[language] = '';
      } else {
        this.videoPreviewUrls[language] = '';
      }

      switch (language) {
      case 'English':
        this.component[`base64MediaEnglish`] = undefined;
        break;
      case 'Dutch':
        this.component[`base64MediaDutch`] = undefined;
        break;
      case 'German':
        this.component[`base64MediaGerman`] = undefined;
        break;
      case 'French':
        this.component[`base64MediaFrench`] = undefined;
        break;
    }
    }
  }

  isLanguageFilled(lang: string): boolean {
    const textField = this.component[this.getLanguageField('text', lang)];
    return !!textField;
  }

  getLanguageField(fieldName: string, language?: string): string {
    const langKey = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }

  get currentLanguage() {
    return this.languageService.currentLanguage
  }

  deleteImage(): void {
    this.imagePreviewUrls[this.currentLanguage] = '';

    switch (this.currentLanguage) {
        case 'English':
          this.component.imageEnglish = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaEnglish = undefined;
          break;
        case 'Dutch':
          this.component.imageDutch = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaDutch = undefined;
          break;
        case 'German':
          this.component.imageGerman = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaGerman = undefined;
          break;
        case 'French':
          this.component.imageFrench = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaFrench = undefined;
          break;
      }

    const fileInput = document.querySelector(`input[type="file"]#fileInput`) as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }

  deleteVideo(): void {
    this.videoPreviewUrls[this.currentLanguage] = '';

    switch (this.currentLanguage) {
        case 'English':
          this.component.videoEnglish = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaEnglish = undefined;
          break;
        case 'Dutch':
          this.component.videoDutch = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaDutch = undefined;
          break;
        case 'German':
          this.component.videoGerman = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaGerman = undefined;
          break;
        case 'French':
          this.component.videoFrench = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaFrench = undefined;
          break;
      }

    const fileInput = document.querySelector(`input[type="file"]#fileInputVideo`) as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }
}
