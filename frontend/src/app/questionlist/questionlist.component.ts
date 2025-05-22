import { Component, Input } from '@angular/core';
import { ModuleDTO, QuestionDTO } from '../types';
import { LanguageService } from '../language.service';
import { SharedModule } from '../../shared/shared.module';

@Component({
  selector: 'app-questionlist',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './questionlist.component.html',
  styleUrl: './questionlist.component.css'
})
export class QuestionlistComponent {
  @Input() module!: ModuleDTO;
  @Input() questionImages: { [key: string]: File | null } = {};

  constructor(private languageService: LanguageService) {}

  getLanguageField(fieldName: string, language?: string): string {
    const key = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${key.charAt(0).toUpperCase() + key.slice(1)}`;
  }

  removeQuestion(idx: number): void {
    this.module.questions!.splice(idx, 1);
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

  deleteImage(questionIndex: number): void {
    const question = this.module.questions![questionIndex];
    switch (this.currentLanguage) {
      case 'English':
        question.imageEnglish = undefined;
        break;
      case 'German':
        question.imageGerman = undefined;
        break;
      case 'French':
        question.imageFrench = undefined;
        break;
      case 'Dutch':
        question.imageDutch = undefined;
        break;
    }
    if (question.previewUrls) {
      delete question.previewUrls[this.currentLanguage];
    }
  }

  addOption(q: QuestionDTO): void {
    if (q.options!.length < 4) {
      q.options!.push({
        textEnglish: '',
        textGerman: '',
        textFrench: '',
        textDutch: '',
        isCorrect: false
      });
    }
  }

  removeOption(q: QuestionDTO, idx: number): void {
    if (q.options!.length > 2) {
      q.options!.splice(idx, 1);
    }
  }

  get currentLanguage(): string {
    return this.languageService.currentLanguage;
  }
}