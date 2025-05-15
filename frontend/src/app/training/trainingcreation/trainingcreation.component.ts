import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { ModuleService } from '../../module/module.service';
import { NgClass } from '@angular/common';
import { ComponentDTO, ModuleDTO, Training } from '../../types';
import { Router, RouterModule } from '@angular/router';
import { ComponentService } from '../../component/component.service';
import { SharedModule } from '../../../shared/shared.module';
import { SaveServiceService } from '../../save-service.service';
import { AuthService } from '../../auth/auth.service';
import { ExamPopupService } from '../exampopup/exampopup.service';
import { LanguageselectbuttonsComponent } from "../../sharedui/languageselectbuttons/languageselectbuttons.component";
import { LanguageService } from '../../language.service';
import { ModulelistComponent } from "../../sharedui/modulelist/modulelist.component";

@Component({
  selector: 'app-trainingcreation',
  standalone: true,
  imports: [NgClass, SharedModule, RouterModule, LanguageselectbuttonsComponent, ModulelistComponent],
  templateUrl: './trainingcreation.component.html',
  styleUrls: ['./trainingcreation.component.css']
})
export class TrainingcreationComponent {
  steps: string[] = ["BASIC_SETUP", "MODULES", "PREVIEW"];
  messages: string[] = ["TITLE_DESC_REQUIRED", "TRAINING_CREATE_SUCCESS", "TRAINING_CREATE_FAILURE", "TITLE_CANNOT_BE_THE_SAME_AS_EXISTING_TRAINING"];
  currentStep: number = 1;
  training: Training = {} as Training;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  selectedFile?: File;
  trainingModules: ModuleDTO[] = [];
  products: any = [] ;

  userData: any = [];
  bannerImagePreview: string | null = null;
  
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
      this.training.nameDutch, this.training.descriptionDutch, this.training.active, this.training.product,
      this.selectedFile
    );
  }

  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0];
    this.trainingService.generatePreview(this.selectedFile);
  
    event.target.value = '';
  }

  getImagePreviewUrl() {
    return this.trainingService.imagePreviewUrl;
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

    this.trainingService.getAllTraining().subscribe((trainings: Training[]) => {
      for (let training of trainings) {
        if (
          this.training.nameEnglish === training.nameEnglish ||
          this.training.nameDutch === training.nameDutch ||
          this.training.nameGerman === training.nameGerman ||
          this.training.nameFrench === training.nameFrench
        ) {
          this.isSuccess = false;
          this.saveMessage = this.messages[3];
          setTimeout(() => (this.saveMessage = undefined), 3000);
          return;
        }
      }
    });

    this.loading = true;  
    this.saveMessage = undefined;  
    this.training.modules = this.trainingModules;  

    console.log(this.trainingModules)

    const formData = new FormData();
    formData.append('training', new Blob([JSON.stringify(this.training)], { type: 'application/json' }));

    // Append training banner image
    if (this.selectedFile) {
      formData.append('imageFile', this.selectedFile);
    }
    // Append question images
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
      // Append component media
      mod.components?.forEach((component, componentIndex) => {
        this.languageService.languages.forEach((lang) => {
          const imageField = `image${lang}` as keyof ComponentDTO;
          const videoField = `video${lang}` as keyof ComponentDTO;
          if (component[imageField]) {
            formData.append(
              `componentImages[${moduleIndex}][${componentIndex}][${lang}]`,
              component[imageField] as File
            );
          }
          if (component[videoField]) {
            formData.append(
              `componentVideos[${moduleIndex}][${componentIndex}][${lang}]`,
              component[videoField] as File
            );
          }
        });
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
            this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-training/` + createdTraining.id], { state: { step: 3 } });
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
        this.trainingService.imagePreviewUrl = '';
      });
  }

  isLanguageFilled(lang: string): boolean {
    const nameField = this.training[this.getLanguageField('name', lang)];
    const descriptionField = this.training[this.getLanguageField('description', lang)];
    return !!(nameField && descriptionField);
  }

  getLanguageField(fieldName: string, language?: string): string {
    const langKey = (language || this.languageService.currentLanguage).toLowerCase();
    return `${fieldName}${langKey.charAt(0).toUpperCase() + langKey.slice(1)}`;
  }

  get currentLanguage(): string {
    return this.languageService.currentLanguage;
  } 

  deleteBannerImage(): void {
    this.trainingService.imagePreviewUrl = '';
    this.selectedFile = undefined;
  }
}
