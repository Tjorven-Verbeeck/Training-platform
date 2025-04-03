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
  selectedFile: File | null = null;
  selectedImage: File | null = null;
  selectedVideo: File | null = null;
  imagePreviewUrls: { [key: string]: string } = {};
  videoPreviewUrls: { [key: string]: string } = {};
  previewUrl?: string;
  userData: any = [];

  componentImages: { [key: string]: File | null } = {}; 
  componentVideos: { [key: string]: File | null } = {}; 
  componentTexts: { [key: string]: string } = {}; 

  constructor(private service: ComponentService, private router: Router, private authService: AuthService) { }

  setLanguage(language: string) {
    this.currentLanguage = language;
  }

  async ngOnInit(): Promise<void> {
    this.service.getSpecificComponent(Number(this.id))
      .then((c) => {
        console.log("Fetched component:", c);
        if (c) {
          this.component = c
          this.languages.forEach(lang => {
            this.loadBaseFile(this.component, lang)
          });
          console.log(this.imagePreviewUrls)
        } else {
          console.error("Component is null or undefined.");
        }
      })
      .catch((error) => {
        console.error("Failed to fetch component:", error);
      });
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

  loadBaseFile(component: ComponentDTO, language: string){
    const type = this.service.getMediaType(component)
    const file = this.service.getMediaByLanguage(component, language)
    switch (type) {
      case "image/jpeg":
        this.generatePreviewFromBase64(file, language, 'image');
        break;
      case "video/mp4":
        this.generatePreviewFromBase64(file, language, 'video');
        break;
    }
  }

  onImageFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.componentImages[this.currentLanguage] = file; 
      this.componentVideos[this.currentLanguage] = null; 
      this.generatePreviewFromFile(file, this.currentLanguage, 'image');
  
      event.target.value = '';
    }
  }
  
  onVideoFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.componentVideos[this.currentLanguage] = file; 
      this.componentImages[this.currentLanguage] = null; 
      this.generatePreviewFromFile(file, this.currentLanguage, 'video');
  
      event.target.value = '';
    }
  }

  onTextChange(event: any): void {
    const text = event.target.value;
    this.componentTexts[this.currentLanguage] = text;
  }

  updateComponentData(): void {
    this.loading = true;
    this.saveMessage = undefined;

    const formData = new FormData();
    formData.append("component", new Blob([JSON.stringify(this.component)], { type: 'application/json' }));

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
    Object.keys(this.componentTexts).forEach((lang) => {
      formData.append(`text_${lang}`, this.componentTexts[lang]);
    });

    const savePromise = this.service.updateComponent(formData);

    savePromise
      .then((response) => {          
          if (response.imagePathEnglish  || response.videoPathEnglish || response.videoPathDutch || response.imagePathDutch || response.videoPathGerman || response.imagePathGerman || response.videoPathFrench || response.imagePathFrench || (!this.selectedImage && !this.selectedVideo)) {
           console.log("its being done");
            this.component.imagePathEnglish = response.imagePathEnglish;
            this.component.videoPathEnglish = response.videoPathEnglish;
            this.component.imagePathDutch = response.imagePathDutch;
            this.component.videoPathDutch = response.videoPathDutch;
            this.component.imagePathGerman = response.imagePathGerman;
            this.component.videoPathGerman = response.videoPathGerman;
            this.component.imagePathFrench = response.imagePathFrench;
            this.component.videoPathFrench = response.videoPathFrench;
            this.isSuccess = true;
            this.saveMessage = "MEDIA_UPLOAD_SUCCESS";
          } else {
            throw new Error("No media path returned");
          }
        }
      )

      .catch(() => {
        this.isSuccess = false;
        this.saveMessage = "COMPONENT_UPDATE_FAILURE";
      })
      .finally(() => {
        this.loading = false;
        setTimeout(() => (this.saveMessage = undefined), 3000);
        this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-module/${this.component.moduleId}`]);
      });
    }      

    generatePreviewFromBase64(file: string | null, language: string, type: 'image' | 'video'): void {
      console.log(file)
      console.log(language)
      if (file) {
        if (type === 'image') {
          this.imagePreviewUrls[language] = file;
          console.log(this.imagePreviewUrls)
        } else if (type === 'video') {
          this.videoPreviewUrls[language] = file;
        }
      } 
      else {
        if (type === 'image') {
          this.imagePreviewUrls[language] = '';
          console.log(this.imagePreviewUrls)
        } else {
          this.videoPreviewUrls[language] = '';
        }
      }
    }

  generatePreviewFromFile(file: File | null, language: string, type: 'image' | 'video'): void {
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
    if (!this.component) {
      return false;
    }
    const textField = this.component[this.getLanguageField('text', lang)];
    const imageField = this.component[this.getLanguageField('image', lang)];
    const videoField = this.component[this.getLanguageField('video', lang)];
    return !!(textField || ((imageField && !videoField) || (!imageField && videoField)));
  }
  
  getLanguageField(fieldName: string, language?: string): string {
    const langKey = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }
}
