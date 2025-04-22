import { Component } from '@angular/core';
import { ComponentDTO, ModuleDTO } from '../../types';
import { ModuleService } from '../module.service';
import { NgClass } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Router } from '@angular/router';
import { ComponentService } from '../../component/component.service';
import { SharedModule } from '../../../shared/shared.module';
import { SaveServiceService } from '../../save-service.service';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-modulecreation',
  standalone: true,
  imports: [NgClass, SharedModule, RouterModule],
  templateUrl: './modulecreation.component.html',
  styleUrl: './modulecreation.component.css'
})

export class ModulecreationComponent {
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';  
  steps: string[] = ["BASIC_SETUP", "COMPONENTS", "PREVIEW"];
    currentStep: number = 1;
    saveMessage?: string;
    isSuccess?: boolean;
    loading: boolean = false;
    trainingId?: number | null;
    userData: any = [];

    moduleComponents: ComponentDTO[] = [];

    constructor(
        private moduleService: ModuleService,
        private componentService: ComponentService,
        private router: Router,
        private saveService: SaveServiceService,
        private route: ActivatedRoute,
        private authService: AuthService
    ) {
        this.route.paramMap.subscribe(params => {
            const id = params.get('id');
            console.log(id)
            this.trainingId = id ? +id : null;
            if (this.trainingId) {
                const currentModule = this.moduleService.getCurrentModule();
                if (currentModule) {
                    currentModule.trainingID = this.trainingId;
                }
            }
        });
    }

    setLanguage(language: string) {
      this.currentLanguage = language;
    }

    async ngOnInit() {
        if (!this.moduleService.getCurrentModule()) {
            this.moduleService.setCurrentModule({} as ModuleDTO);
        }
        this.moduleComponents = this.componentService.getComponents();
        console.log('Components to attach:', this.moduleComponents);

        const currentModule = this.moduleService.getCurrentModule();
        if (currentModule) {
            currentModule.nameEnglish = this.saveService.getModuleName('English');
            currentModule.descriptionEnglish = this.saveService.getModuleDescription('English');
            currentModule.nameGerman = this.saveService.getModuleName('German');
            currentModule.descriptionGerman = this.saveService.getModuleDescription('German');
            currentModule.nameFrench = this.saveService.getModuleName('French');
            currentModule.descriptionFrench = this.saveService.getModuleDescription('French');
            currentModule.nameDutch = this.saveService.getModuleName('Dutch');
            currentModule.descriptionDutch = this.saveService.getModuleDescription('Dutch');
            currentModule.active = this.saveService.getModuleActive();
        }
        try {
            this.userData = await this.authService.getUserData();
          } catch (error) {
            console.error('Error fetching user data:', error);
            this.userData = null;
        }
    }

    get module(): ModuleDTO {
        return this.moduleService.getCurrentModule()!;
    }

    setStep(step: number) {
        this.currentStep = step;
        this.saveService.setModuleDetails(
          this.module.nameEnglish, this.module.descriptionEnglish, 
          this.module.nameGerman, this.module.descriptionGerman, 
          this.module.nameFrench, this.module.descriptionFrench, 
          this.module.nameDutch, this.module.descriptionDutch,
          this.module.active,);
    }

    toggleActive(event: any): void {
        this.module.active = event.target.checked;
    }

    saveModule() {
        if (!this.module.nameEnglish || !this.module.descriptionEnglish) {
            this.isSuccess = false;
            this.saveMessage = "TITLE_DESC_REQUIRED";
            setTimeout(() => (this.saveMessage = undefined), 3000);
            return;
        }
        
        this.loading = true;
        this.saveMessage = undefined;

        console.log(this.moduleComponents);

        this.module.components = this.moduleComponents;

        if (this.trainingId) {
            this.module.trainingID = this.trainingId;
            this.moduleService.createModule(this.module)
                .then(() => {
                    this.isSuccess = true;
                    this.saveMessage = "MODULE_CREATE_SUCCESS";
                    this.saveService.resetModule();
                    setTimeout(() => this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-training/${this.trainingId}`]), 1000);
                })
                .catch(() => {
                    this.isSuccess = false;
                    this.saveMessage = "MODULE_CREATE_FAILURE";
                })
                .finally(() => {
                    this.componentService.clearComponents();
                    this.loading = false;
                    setTimeout(() => (this.saveMessage = undefined), 3000);
                });
        } else {
            this.moduleService.addModule(this.module);
            setTimeout(() => this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/training-creation']), 1000);
        }
    }

    navigateToComponentCreation() {
        this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/component-creation'], { 
            queryParams: { 
                moduleId: this.module.id, 
                trainingId: this.trainingId 
            } 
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
}
