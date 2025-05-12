import { Component, Input } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';
import { LanguageService } from '../../language.service';
import { ComponentDTO, ModuleDTO, Training } from '../../types';

@Component({
  selector: 'app-languageselectbuttons',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './languageselectbuttons.component.html',
  styleUrl: './languageselectbuttons.component.css'
})
export class LanguageselectbuttonsComponent {
  @Input() components?: ComponentDTO[]
  @Input() module?: ModuleDTO
  @Input() training?: Training
  @Input() component?: ComponentDTO
  @Input() imagePreviewUrls?: { [key: string]: string | null }
  @Input() videoPreviewUrls?: { [key: string]: string | null }
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';

  constructor(private languageService: LanguageService){}

  setLanguage(lang: string, components?: ComponentDTO[]) {
    this.currentLanguage = lang;
    this.languageService.setLanguage(lang);
    if (components) {
      this.languageService.updateShowComponents(components);
    }
  }

  isLanguageFilled(lang: string): boolean {
    if (this.module) {
      const nameField = this.module[this.getLanguageField('name', lang)];
      const descriptionField = this.module[this.getLanguageField('description', lang)];
      return !!(nameField && descriptionField && (nameField !== '' && descriptionField !== ''));
    } else if (this.training) {
      const nameField = this.training[this.getLanguageField('name', lang)];
      const descriptionField = this.training[this.getLanguageField('description', lang)];
      return !!(nameField && descriptionField && (nameField !== '' && descriptionField !== ''));
    } else if (this.component) {
      // console.log(this.componentImages?[lang]: null)
      // console.log(this.componentVideos?[lang]: null)
      const textField = this.component[this.getLanguageField('text', lang)];
      const imageField = this.imagePreviewUrls ? this.imagePreviewUrls[lang] : null;
      const videoField = this.videoPreviewUrls ? this.videoPreviewUrls[lang] : null;
      return !!((textField && textField !== '') || !!imageField || !!videoField);
    }
    return false;
  }

  getLanguageField(fieldName: string, language?: string): string {
    const langKey = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }
}
