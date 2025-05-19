import { Component, Input } from '@angular/core';
import { ComponentDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { ComponentService } from '../component.service';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { MediaviewComponent } from "../../sharedui/mediaview/mediaview.component";
import { LanguageselectbuttonsComponent } from "../../sharedui/languageselectbuttons/languageselectbuttons.component";
import { LanguageService } from '../../language.service';

@Component({
  selector: 'app-component-edit',
  standalone: true,
  imports: [SharedModule, MediaviewComponent, LanguageselectbuttonsComponent],
  templateUrl: './component-edit.component.html',
  styleUrl: './component-edit.component.css'
})
export class ComponentEditComponent {
  @Input("id") id: string = "";
  steps: string[] = ["BASIC_SETUP", "PREVIEW"];
  currentStep: number = 1;
  component: ComponentDTO = {} as ComponentDTO;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  imagePreviewUrls: { [key: string]: string } = {};
  videoPreviewUrls: { [key: string]: string } = {};
  userData: any = [];
  componentImages: { [key: string]: File | null } = {};
  componentVideos: { [key: string]: File | null } = {};

  constructor(
    private service: ComponentService,
    private router: Router,
    private authService: AuthService, private languageService: LanguageService
  ) { }

  async ngOnInit(): Promise<void> {
    this.languageService.setLanguage("English");
    try {
      const component = await this.service.getSpecificComponent(Number(this.id));
      console.log("Fetched component:", component);
      if (component) {
        this.component = component;
        this.languageService.languages.forEach(lang => {
          const media = this.getMediaByLanguage(lang);
          if (media) {
            if (this.component.mediaType === "image/jpeg") {
              this.imagePreviewUrls[lang] = media;
            } else if (this.component.mediaType === "video/mp4") {
              this.videoPreviewUrls[lang] = media;
            }
          }
        });
      } else {
        console.error("Component is null or undefined.");
      }
    } catch (error) {
      console.error("Failed to fetch component:", error);
    }

    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  setStep(step: number): void {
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

  updateComponentData(): void {
    this.loading = true;
    this.saveMessage = undefined;
    if ((this.component.textEnglish?.trim() == '' || this.component.textEnglish == undefined)) {
      this.saveMessage = "ENGLISH_COMPONENT_CANNOT_BE_EMPTY"
      this.loading = false
      return
    }

    const formData = new FormData();
    const updateDTO = {
      id: this.component.id,
      active: this.component.active,
      textEnglish: this.component.textEnglish,
      textDutch: this.component.textDutch,
      textGerman: this.component.textGerman,
      textFrench: this.component.textFrench,
      moduleId: this.component.moduleId
    };
    formData.append('component', new Blob([JSON.stringify(updateDTO)], { type: 'application/json' }));

    Object.keys(this.componentImages).forEach((lang) => {
  if (this.componentImages[lang]) {
    formData.append(`componentImages${lang}`, this.componentImages[lang]!);
  }
});
Object.keys(this.componentVideos).forEach((lang) => {
  if (this.componentVideos[lang]) {
    formData.append(`videoFile${lang}`, this.componentVideos[lang]!);
  }
});



    formData.forEach((value, key) => {
      if (value instanceof File) {
        console.log(`${key}: ${value.name}`);
      } else {
        console.log(`${key}: ${value}`);
      }
    });

    this.service.updateComponent(formData)
      .then(() => {
        this.isSuccess = true;
        this.saveMessage = "COMPONENT_UPDATE_SUCCESS";
        setTimeout(() => {
          this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-module/${this.component.moduleId}`]);
        }, 1000);
      })
      .catch((error) => {
        console.error("Error updating component:", error);
        this.isSuccess = false;
        this.saveMessage = "COMPONENT_UPDATE_FAILURE";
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
        const base64 = reader.result as string;
        const field = `base64Media${language}`;
    this.component = {
      ...this.component,
      [field]: base64
    };
      };
    } else {
      if (type === 'image') {
        this.imagePreviewUrls[language] = '';
      } else {
        this.videoPreviewUrls[language] = '';
      }
    }
    
  }

  getMediaByLanguage(language: string): string | null {
    switch (language) {
      case 'English': return this.component.base64MediaEnglish ?? null;
      case 'Dutch': return this.component.base64MediaDutch ?? null;
      case 'German': return this.component.base64MediaGerman ?? null;
      case 'French': return this.component.base64MediaFrench ?? null;
      default: return null;
    }
  }

  isLanguageFilled(lang: string): boolean {
    if (!this.component) return false;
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

    switch (this.getCurrentLanguage()) {
        case 'English':
          this.component.imageEnglish = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaEnglish = undefined;
          break;
        case 'Dutch':
          this.component.imageDutch = undefined;
          this.component.base64MediaDutch = undefined;
          break;
        case 'German':
          this.component.imageGerman = undefined;
          this.component.base64MediaGerman = undefined;
          break;
        case 'French':
          this.component.imageFrench = undefined;
          this.component.base64MediaFrench = undefined;
          break;
      }

    const fileInput = document.querySelector(`input[type="file"]#fileInput`) as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }

  deleteVideo(): void {
    this.videoPreviewUrls[this.getCurrentLanguage()] = '';

    switch (this.getCurrentLanguage()) {
        case 'English':
          this.component.videoEnglish = undefined;
          this.component.mediaType = undefined;
          this.component.base64MediaEnglish = undefined;
          break;
        case 'Dutch':
          this.component.videoDutch = undefined;

          this.component.base64MediaDutch = undefined;
          break;
        case 'German':
          this.component.videoGerman = undefined;
          this.component.base64MediaGerman = undefined;
          break;
        case 'French':
          this.component.videoFrench = undefined;
          this.component.base64MediaFrench = undefined;
          break;
      }

    const fileInput = document.querySelector(`input[type="file"]#fileInputVideo`) as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }
}
