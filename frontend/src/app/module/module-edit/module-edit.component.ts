import { Component, Input } from '@angular/core';
import { ModuleDTO, QuestionDTO } from '../../types';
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
  @Input("id") id: string =""; 
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';  
  steps: string[] = ["BASIC_SETUP", "COMPONENTS", "QUESTIONPOOL", "PREVIEW"]
  currentStep: number = 1
  module : ModuleDTO = {} as ModuleDTO
  saveMessage?: string
  isSuccess?: boolean
  loading: boolean = false;
  userData: any = [];

  constructor(private moduleService: ModuleService, private router: Router, private authService: AuthService){}

  setLanguage(language: string) {
    this.currentLanguage = language;
  }

  async ngOnInit(): Promise<void> {
    this.moduleService.getSpecificModule(Number(this.id)).subscribe(
      m =>{
        this.module = m;
        console.log("Fetched module:", this.module)
      }
    )
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
  }
  }

  setStep(step: number){
    this.currentStep = step
  }

  toggleActive(event: any): void {
    this.module.active = event.target.checked;
  }

  updateModule(){
    if (!this.module.nameEnglish || !this.module.descriptionEnglish) {
      this.isSuccess = false;
      this.saveMessage = "TITLE_DESC_REQUIRED";
      setTimeout(() => (this.saveMessage = undefined), 3000);
      return;
    }

    this.loading = true
    this.saveMessage = undefined

    this.moduleService.updateModule(this.module)
      .then(()=>{
        this.isSuccess = true
        this.saveMessage = "MODULE_UPDATE_SUCCESS"
        this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-training/${this.module.trainingID}`])
      })
      .catch((error)=> {
        console.error("Error updating module:", error)
        this.isSuccess = false
        this.saveMessage = "MODULE_UPDATE_FAILURE"
      })
      .finally(()=>{
        this.loading = false;
        setTimeout(()=> this.saveMessage = undefined, 3000)
      })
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

  // Method to add a question
  addQuestion(): void {
  this.module.questions!.push({
    type:        'Multiple Choice',
    textEnglish: '', textGerman: '', textFrench: '', textDutch: '',
    options: [{ textEnglish: '', textGerman: '', textFrench: '', textDutch: '', isCorrect: false }]
  });
  }

  // Method to remove a question
  removeQuestion(idx: number): void {
    this.module.questions!.splice(idx, 1);
  }

  // Method to add an option to a question
  addOption(q: QuestionDTO): void {
    q.options!.push({ textEnglish: '', textGerman: '', textFrench: '', textDutch: '', isCorrect: false });
  }

  // Method to remove an option from a question
  removeOption(q: QuestionDTO, idx: number): void {
    q.options!.splice(idx, 1);
  }

}
