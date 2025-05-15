import { Component, Input } from '@angular/core';
import { ComponentDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { ComponentService } from '../component.service';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-component-edit',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './component-edit.component.html',
  styleUrl: './component-edit.component.css'
})
export class ComponentEditComponent {
  @Input("id") id: string = "";
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';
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
    private authService: AuthService
  ) { }

  setLanguage(language: string) {
    this.currentLanguage = language;
  }

  async ngOnInit(): Promise<void> {
    try {
      const component = await this.service.getSpecificComponent(Number(this.id));
      console.log("Fetched component:", component);
      if (component) {
        this.component = component;
        this.languages.forEach(lang => {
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

  updateComponentData(): void {
    this.loading = true;
    this.saveMessage = undefined;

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

    this.languages.forEach((lang) => {
      const imageField = `image${lang}` as keyof ComponentDTO;
      const videoField = `video${lang}` as keyof ComponentDTO;
      formData.append(`images[${lang}]`, this.component[imageField] ? this.component[imageField] as File : new Blob([]));
      formData.append(`videos[${lang}]`, this.component[videoField] ? this.component[videoField] as File : new Blob([]));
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
    const langKey = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }
}