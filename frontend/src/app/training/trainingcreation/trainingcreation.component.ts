import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { ModuleService } from '../../module/module.service';
import { NgClass } from '@angular/common';
import { ModuleDTO, Training } from '../../types';
import { Router, RouterModule } from '@angular/router';
import { ComponentService } from '../../component/component.service';
import { SharedModule } from '../../../shared/shared.module';
import { SaveServiceService } from '../../save-service.service';
import { AuthService } from '../../auth/auth.service';
import { ExamPopupService } from '../exampopup/exampopup.service';
import { LanguageselectbuttonsComponent } from "../../sharedui/languageselectbuttons/languageselectbuttons.component";
import { LanguageService } from '../../language.service';

@Component({
  selector: 'app-trainingcreation',
  standalone: true,
  imports: [NgClass, SharedModule, RouterModule, LanguageselectbuttonsComponent],
  templateUrl: './trainingcreation.component.html',
  styleUrls: ['./trainingcreation.component.css']
})
export class TrainingcreationComponent {
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';
  steps: string[] = ["BASIC_SETUP", "MODULES", "PREVIEW"];
  messages: string[] = ["TITLE_DESC_REQUIRED", "TRAINING_CREATE_SUCCESS", "TRAINING_CREATE_FAILURE"];
  currentStep: number = 1;
  training: Training = {} as Training;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  selectedFile?: File;
  imagePreviewUrls: { [key: string]: string } = {};
  trainingModules: ModuleDTO[] = [];  
  products: any = [] ;

  userData: any = [];
  

  constructor(
    private trainingService: TrainingService, 
    private moduleService: ModuleService, 
    private componentService: ComponentService, 
    private saveService: SaveServiceService,
    private router: Router,
    private authService: AuthService,
    private popupService: ExamPopupService,
    private languageService: LanguageService
  ) {}

  setLanguage(language: string) {
    this.currentLanguage = language;
  }

  async ngOnInit() {
    this.componentService.moduleCounter++;  
    console.log(this.componentService.moduleCounter);
    
    this.trainingModules = this.moduleService.getModules();
    console.log('Modules to attach:', this.trainingModules);

    this.training.nameEnglish = this.saveService.getTrainingName('English');
    this.training.descriptionEnglish = this.saveService.getTrainingDescription('English');
    this.training.nameGerman = this.saveService.getTrainingName('German');
    this.training.descriptionGerman = this.saveService.getTrainingDescription('German');
    this.training.nameFrench = this.saveService.getTrainingName('French');
    this.training.descriptionFrench = this.saveService.getTrainingDescription('French');
    this.training.nameDutch = this.saveService.getTrainingName('Dutch');
    this.training.descriptionDutch = this.saveService.getTrainingDescription('Dutch');
    
    this.selectedFile = this.saveService.getTrainingImage();
    this.training.active = this.saveService.getTrainingActive();
    this.training.product = this.saveService.getProduct();

    try {
      this.userData = await this.authService.getUserData();
      this.products = this.userData.products
      this.training.product = this.products[0]
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
  }
  }

  setStep(step: number) {
    this.currentStep = step;
    
    this.saveService.setTrainingDetails(
      this.training.nameEnglish, this.training.descriptionEnglish, 
      this.training.nameGerman, this.training.descriptionGerman, 
      this.training.nameFrench, this.training.descriptionFrench, 
      this.training.nameDutch, this.training.descriptionDutch,this.training.active,this.training.product, 
      this.selectedFile 
    );
  }

  generatePreview(file: File | undefined, language: string): void {
    if (file) {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => {
        this.imagePreviewUrls[language] = reader.result as string;
        }
      } else {
      this.imagePreviewUrls[language] = '';
    }
  }
  
  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0];
    this.generatePreview(this.selectedFile, this.getCurrentLanguage());
  
    event.target.value = '';
  }

  getCurrentLanguage(){
    return this.languageService.currentLanguage
  }
  
  toggleActive(event: any): void {
    this.training.active = event.target.checked;
  }

  removeModule(index: number) {
    this.trainingModules.splice(index, 1);
  }

  saveTraining() {
    if (!this.training.nameEnglish || !this.training.descriptionEnglish ) {
      this.isSuccess = false;
      this.saveMessage = this.messages[0];  
      setTimeout(() => (this.saveMessage = undefined), 3000);
      return;
    }

    this.loading = true;  
    this.saveMessage = undefined;  
    this.training.modules = this.trainingModules;  

    console.log(this.trainingModules)

    const formData = new FormData();
    formData.append('training', new Blob([JSON.stringify(this.training)], { type: 'application/json' }));
    
    if (this.selectedFile) {
      formData.append('imageFile', this.selectedFile);
    }
    this.trainingModules.forEach((mod, moduleIndex) => {
      mod.questions?.forEach((question, questionIndex) => {
        if (question.imageEnglish) {
          formData.append(
            `questionImages[${moduleIndex}][${questionIndex}][en]`,
            question.imageEnglish
          );
        }
        if (question.imageGerman) {
          formData.append(
            `questionImages[${moduleIndex}][${questionIndex}][de]`,
            question.imageGerman
          );
        }
        if (question.imageFrench) {
          formData.append(
            `questionImages[${moduleIndex}][${questionIndex}][fr]`,
            question.imageFrench
          );
        }
        if (question.imageDutch) {
          formData.append(
            `questionImages[${moduleIndex}][${questionIndex}][nl]`,
            question.imageDutch
          );
        }
      });
    })
    
    this.trainingService.saveTraining(formData)
      .then((createdTraining) => {
        this.training = {} as Training; 
        this.selectedFile = undefined;
        this.isSuccess = true;
        this.saveMessage = this.messages[1];  
        this.popupService.showConfirmPopup().then((confirmed) => {
          if (confirmed) {
            this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-training/` + createdTraining.id], {state: { step: 3 }});
          } else if (!confirmed) {
            this.router.navigate([`/${this.userData.role?.toLowerCase()}/training-overview`]);
          }  
        });
      })
      .catch(() => {
        this.isSuccess = false;  
        this.saveMessage = this.messages[2];  
      })
      .finally(() => {
        this.loading = false;  
        setTimeout(() => this.saveMessage = undefined, 3000);  
        this.moduleService.clearModules();  
      });
  }
  
  isLanguageFilled(lang: string): boolean {
    const nameField = this.training[this.getLanguageField('name', lang)];
    const descriptionField = this.training[this.getLanguageField('description', lang)];
    return !!(nameField && descriptionField);  
  }
  
  getLanguageField(fieldName: string, language?: string): string {
    const langKey = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }
}
