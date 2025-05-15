import { Component, Input } from '@angular/core';
import { ModuleDTO, QuestionDTO, ComponentDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { ModuleService } from '../module.service';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-module-edit',
  standalone: true,
  imports: [SharedModule, RouterLink],
  templateUrl: './module-edit.component.html',
  styleUrl: './module-edit.component.css'
})
export class ModuleEditComponent {
  @Input("id") id: string = "";
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';
  steps: string[] = ["BASIC_SETUP", "COMPONENTS", "QUESTIONPOOL", "PREVIEW"];
  currentStep: number = 1;
  module: ModuleDTO = {} as ModuleDTO;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  userData: any = [];
  questionImages: { [key: string]: File | null } = {};
  componentImages: { [key: string]: File | null } = {};
  componentVideos: { [key: string]: File | null } = {};

  constructor(
    private moduleService: ModuleService,
    private router: Router,
    private authService: AuthService
  ) { }

  setLanguage(language: string) {
    this.currentLanguage = language;
  }

  async ngOnInit(): Promise<void> {
    try {
      this.userData = await this.authService.getUserData();
    } catch {
      this.userData = null;
    }

    this.moduleService.getSpecificModule(+this.id).subscribe(m => {
      this.module = m;
      this.module.questions?.forEach((q) => {
        q.previewUrls = {};
        if (q.pictureEnglish?.length) {
          q.previewUrls['English'] = this.byteArrayToDataUrl(q.pictureEnglish);
        }
        if (q.pictureGerman?.length) {
          q.previewUrls['German'] = this.byteArrayToDataUrl(q.pictureGerman);
        }
        if (q.pictureFrench?.length) {
          q.previewUrls['French'] = this.byteArrayToDataUrl(q.pictureFrench);
        }
        if (q.pictureDutch?.length) {
          q.previewUrls['Dutch'] = this.byteArrayToDataUrl(q.pictureDutch);
        }
      });

      this.module.components?.forEach((c, index) => {
        this.languages.forEach(lang => {
          const imageKey = `${index}-${lang}`;
          const videoKey = `${index}-${lang}`;
          this.componentImages[imageKey] = null;
          this.componentVideos[videoKey] = null;
        });
      });
    });
  }

  setStep(step: number) {
    this.currentStep = step;
  }

  toggleActive(event: any): void {
    this.module.active = event.target.checked;
  }

  updateModule(): void {
    if (!this.module.nameEnglish || !this.module.descriptionEnglish) {
      this.isSuccess = false;
      this.saveMessage = "TITLE_DESC_REQUIRED";
      setTimeout(() => (this.saveMessage = undefined), 3000);
      return;
    }

    this.loading = true;
    this.saveMessage = undefined;

    // Restore question images from previews if no new file is selected
    this.module.questions?.forEach(q => {
      if ((!q.pictureEnglish || q.pictureEnglish.length === 0) && q.previewUrls?.['English']) {
        q.pictureEnglish = this.dataUrlToByteArray(q.previewUrls['English']);
      }
      if ((!q.pictureGerman || q.pictureGerman.length === 0) && q.previewUrls?.['German']) {
        q.pictureGerman = this.dataUrlToByteArray(q.previewUrls['German']);
      }
      if ((!q.pictureFrench || q.pictureFrench.length === 0) && q.previewUrls?.['French']) {
        q.pictureFrench = this.dataUrlToByteArray(q.previewUrls['French']);
      }
      if ((!q.pictureDutch || q.pictureDutch.length === 0) && q.previewUrls?.['Dutch']) {
        q.pictureDutch = this.dataUrlToByteArray(q.previewUrls['Dutch']);
      }
    });

    const formData = new FormData();
    formData.append("module", new Blob([JSON.stringify(this.module)], { type: "application/json" }));

    // Append question images
    this.module.questions?.forEach((q, questionIndex) => {
      this.languages.forEach(lang => {
        const imageField = `image${lang}` as keyof QuestionDTO;
        if (q[imageField]) {
          formData.append(
            `questionImages[0][${questionIndex}][${lang.toLowerCase().substring(0, 2)}]`,
            q[imageField] as File
          );
        }
      });
    });

    this.moduleService.updateModule(formData)
      .then(() => {
        this.isSuccess = true;
        this.saveMessage = "MODULE_UPDATE_SUCCESS";
        this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-training/${this.module.trainingID}`]);
      })
      .catch((error) => {
        console.error("Error updating module:", error);
        this.isSuccess = false;
        this.saveMessage = "MODULE_UPDATE_FAILURE";
      })
      .finally(() => {
        this.loading = false;
        setTimeout(() => (this.saveMessage = undefined), 3000);
      });
  }

  isLanguageFilled(lang: string): boolean {
    if (!this.module) {
      return false;
    }
    const nameField = this.module[this.getLanguageField('name', lang)];
    const descriptionField = this.module[this.getLanguageField('description', lang)];
    return !!(nameField && descriptionField);
  }

  getLanguageField(fieldName: string, language?: string): string {
    const langKey = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }

  addQuestion(): void {
    this.module.questions!.push({
      type: 'Multiple Choice',
      textEnglish: '', textGerman: '', textFrench: '', textDutch: '',
      options: [{ textEnglish: '', textGerman: '', textFrench: '', textDutch: '', isCorrect: false }]
    });
  }

  removeQuestion(idx: number): void {
    this.module.questions!.splice(idx, 1);
  }

  addOption(q: QuestionDTO): void {
    q.options!.push({ textEnglish: '', textGerman: '', textFrench: '', textDutch: '', isCorrect: false });
  }

  removeOption(q: QuestionDTO, idx: number): void {
    q.options!.splice(idx, 1);
  }

  onImageFileSelected(event: any, questionIndex: number): void {
    const file = event.target.files[0];
    if (!file) return;

    const question = this.module.questions![questionIndex];

    switch (this.currentLanguage) {
      case 'English':
        question.imageEnglish = file;
        break;
      case 'German':
        question.imageGerman = file;
        break;
      case 'French':
        question.imageFrench = file;
        break;
      case 'Dutch':
        question.imageDutch = file;
        break;
    }

    const reader = new FileReader();
    reader.onload = () => {
      if (!question.previewUrls) question.previewUrls = {};
      question.previewUrls[this.currentLanguage] = reader.result as string;
    };
    reader.readAsDataURL(file);

    event.target.value = '';
  }

  private byteArrayToDataUrl(bytes: number[]): string {
    const binary = bytes.map(b => String.fromCharCode((b + 256) % 256)).join('');
    const base64 = btoa(binary);
    return `data:image/png;base64,${base64}`;
  }

  private dataUrlToByteArray(dataUrl: string): number[] {
    const base64 = dataUrl.split(',')[1];
    const binary = atob(base64);
    const bytes = new Array<number>(binary.length);
    for (let i = 0; i < binary.length; i++) {
      bytes[i] = binary.charCodeAt(i);
    }
    return bytes;
  }
}