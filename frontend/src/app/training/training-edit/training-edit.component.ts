import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TrainingService } from '../training.service';
import { ModuleDTO, Training } from '../../types';
import { NgClass } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';
import { ModulelistComponent } from "../../sharedui/modulelist/modulelist.component";
import { AuthService } from '../../auth/auth.service';
import { first} from 'rxjs';
import { ModuleService } from '../../module/module.service';
import { ComponentService } from '../../component/component.service';
import { SaveServiceService } from '../../save-service.service';

@Component({
  selector: 'app-trainingedit',
  standalone: true,
  imports: [NgClass, SharedModule, RouterLink, ModulelistComponent],
  templateUrl: './training-edit.component.html',
  styleUrls: ['./training-edit.component.css']
})
export class TrainingEditComponent implements OnInit {
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';
  steps: string[] = ["BASIC_SETUP", "MODULES", "EXAM", "PREVIEW"];
  messages: string[] = ["TITLE_DESC_REQUIRED", "TRAINING_UPDATE_SUCCESS", "TRAINING_UPDATE_FAILURE"];
  currentStep: number = 1;
  training: Training = {} as Training;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  selectedFile?: File;
  trainingModules: ModuleDTO[] = [];
  userData: any = [];
  products: any = [];
  bannerImagePreview?: string;

  constructor(
      private trainingService: TrainingService, 
      private moduleService: ModuleService, 
      private componentService: ComponentService, 
      private saveService: SaveServiceService,
      private route: ActivatedRoute,
      private router: Router,
      private authService: AuthService
    ) {}

    setLanguage(language: string) {
      this.currentLanguage = language;
    }

    async ngOnInit() {
      this.route.params.pipe(first()).subscribe(params => {
        const trainingId = +params['id'];
        if (trainingId) {
          const step = history.state.step;
          if (step) {
            this.setStep(step);
          }
          this.trainingService.getTraining(trainingId).then(training => {
            this.training = training;
            this.trainingModules = training.modules || [];
            console.log('Loaded training for editing:', this.training);
            console.log(this.training.modules)
            this.bannerImagePreview = training.bannerBase64;
          }).catch(error => {
            console.error('Error loading training:', error);
          });
        }
      });
    
      this.componentService.moduleCounter++;
      console.log(this.componentService.moduleCounter);
      try {
        this.userData = await this.authService.getUserData();
        this.products = this.userData.products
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
  
    onFileSelected(event: any): void {
      this.selectedFile = event.target.files[0];
    }
  
    toggleActive(event: any): void {
      this.training.active = event.target.checked;
    }
  
    removeModule(index: number) {
      this.trainingModules.splice(index, 1);
    }
  
    saveTraining() {
  if (!this.training.nameEnglish || !this.training.descriptionEnglish) {
    this.isSuccess = false;
    this.saveMessage = this.messages[0];
    setTimeout(() => (this.saveMessage = undefined), 3000);
    return;
  }

  this.loading = true;
  this.saveMessage = undefined;
  this.training.modules = this.trainingModules;

  const formData = new FormData();
  formData.append('training', new Blob([JSON.stringify(this.training)], { type: 'application/json' }));

  if (this.selectedFile) {
    formData.append('imageFile', this.selectedFile);
  } else if (this.bannerImagePreview) {
    formData.append('imageFile', new Blob([])); 
  }

  // Now, update the training
  this.trainingService.updateTraining(this.training.id, formData)
    .then(() => {
      this.isSuccess = true;
      this.saveMessage = this.messages[1];
      this.router.navigate([`/${this.userData.role?.toLowerCase()}/training-overview`]);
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

    clampDynamic(event: any): void {
      const input = event.target;
      const min = parseInt(input.getAttribute('data-min') || '-Infinity', 10);
      const max = parseInt(input.getAttribute('data-max') || 'Infinity', 10);
      let value = +input.value;
    
      if (value > max) value = max;
      if (value < min) value = min;
    
      input.value = value;
    }

    onBannerImageSelected(event: any): void {
      const file = event.target.files[0];
      if (file) {
        const reader = new FileReader();
        reader.onload = (e: any) => {
          this.bannerImagePreview = e.target.result;
        };
        reader.readAsDataURL(file);
      }
      this.onFileSelected(event)
    }

    deleteBannerImage() {
      this.bannerImagePreview = undefined;
      this.selectedFile = undefined;
    }
}
