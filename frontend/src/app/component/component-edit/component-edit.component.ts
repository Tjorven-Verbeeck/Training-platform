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
  selectedFile: File | null = null;
  selectedImage: File | null = null;
  selectedVideo: File | null = null;
  imagePreviewUrls: { [key: string]: string } = {};
  videoPreviewUrls: { [key: string]: string } = {};
  previewUrl?: string;
  userData: any = [];

  componentImages: { [key: string]: File | null } = {}; 
  componentVideos: { [key: string]: File | null } = {}; 

  constructor(private service: ComponentService, private router: Router, private authService: AuthService, private languageService: LanguageService) { }

  async ngOnInit(): Promise<void> {
    this.languageService.setLanguage("English");
    this.service.getSpecificComponent(Number(this.id))
      .then((c) => {
        console.log("Fetched component:", c);
        if (c) {
          this.component = c
          this.languageService.languages.forEach(lang => {
            this.loadBaseFile(this.component, lang)
          });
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
      this.componentImages[this.getCurrentLanguage()] = file; 
      this.componentVideos[this.getCurrentLanguage()] = null; 
      this.generatePreviewFromFile(file, this.getCurrentLanguage(), 'image');
  
      event.target.value = '';
    }
  }
  
  onVideoFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.componentVideos[this.getCurrentLanguage()] = file; 
      this.componentImages[this.getCurrentLanguage()] = null; 
      this.generatePreviewFromFile(file, this.getCurrentLanguage(), 'video');
      event.target.value = '';
    }
  }

  updateComponentData(): void {
    this.loading = true;
    this.saveMessage = undefined;
    if ((this.component.textEnglish?.trim() == '' || this.component.textEnglish == undefined) && !this.component.imagePathEnglish && !this.component.videoPathEnglish){
      this.saveMessage = "ENGLISH_COMPONENT_CANNOT_BE_EMPTY"
      this.loading = false
      return
    }

    const formData = new FormData();
    formData.append("component", new Blob([JSON.stringify(this.component)], { type: 'application/json' }));

    Object.keys(this.componentImages).forEach((lang) => {
      if (this.componentImages[lang]) {
        formData.append(`imageFile${lang}`, this.componentImages[lang]);
      }
    });
    Object.keys(this.componentVideos).forEach((lang) => {
      if (this.componentVideos[lang]) {
        formData.append(`videoFile${lang}`, this.componentVideos[lang] );
      }
    });

    const savePromise = this.service.updateComponent(formData);

    savePromise
      .then((response) => {
        console.log(response)
        console.log(this.component.imagePathEnglish)
            if (response.imagePathEnglish != null  || response.videoPathEnglish) {
              this.component.imagePathEnglish = response.imagePathEnglish;
              this.component.videoPathEnglish = response.videoPathEnglish;
            }
            if (response.videoPathDutch || response.imagePathDutch) {
              this.component.imagePathDutch = response.imagePathDutch;
              this.component.videoPathDutch = response.videoPathDutch;
            }
            if (response.videoPathGerman || response.imagePathGerman) {
              this.component.imagePathGerman = response.imagePathGerman;
              this.component.videoPathGerman = response.videoPathGerman;
            }
            if (response.videoPathFrench || response.imagePathFrench) {
              this.component.imagePathFrench = response.imagePathFrench;
              this.component.videoPathFrench = response.videoPathFrench;
            }
            console.log(this.component.imagePathEnglish)
            this.saveMessage = "MEDIA_UPLOAD_SUCCESS";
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
      if (file) {
        if (type === 'image') {
          this.imagePreviewUrls[language] = file;
        } else if (type === 'video') {
          this.videoPreviewUrls[language] = file;
        }
      } 
      else {
        if (type === 'image') {
          this.imagePreviewUrls[language] = '';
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
    const langKey = (language || this.getCurrentLanguage()).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }

  getCurrentLanguage(){
    return this.languageService.currentLanguage
  }
}
