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
    steps: string[] = ["BASIC_SETUP", "COMPONENTS", "PREVIEW"];
    currentStep: number = 1;
    saveMessage?: string;
    isSuccess?: boolean;
    loading: boolean = false;
    trainingId?: number;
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
        this.route.queryParams.subscribe(params => {
            this.trainingId = +params['trainingId'];
            if (this.trainingId) {
                const currentModule = this.moduleService.getCurrentModule();
                if (currentModule) {
                    currentModule.trainingID = this.trainingId;
                }
            }
        });
    }

    async ngOnInit() {
        if (!this.moduleService.getCurrentModule()) {
            this.moduleService.setCurrentModule({} as ModuleDTO);
        }
        this.moduleComponents = this.componentService.getComponents();
        console.log('Components to attach:', this.moduleComponents);

        const currentModule = this.moduleService.getCurrentModule();
        if (currentModule) {
            currentModule.name = this.saveService.getModuleName();
            currentModule.description = this.saveService.getModuleDescription();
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
        this.saveService.setModuleDetails(this.module.name, this.module.description, this.module.active);
    }

    toggleActive(event: any): void {
        this.module.active = event.target.checked;
    }

    saveModule() {
        if (!this.module.name || !this.module.description) {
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
}
