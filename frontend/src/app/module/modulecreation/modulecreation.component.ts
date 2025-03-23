import { Component } from '@angular/core';
import { ComponentDTO, ModuleDTO } from '../../types';
import { ModuleService } from '../module.service';
import { NgClass } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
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
    steps: string[] = ["BASIC_SETUP", "COMPONENTS", "PREVIEW"]
    currentStep: number = 1
    module : ModuleDTO = {} as ModuleDTO
    saveMessage?: string
    isSuccess?: boolean
    loading: boolean = false;

    moduleComponents: ComponentDTO[] = [];

    userData: any = [];
  
    constructor(private moduleService: ModuleService, private componentService: ComponentService, private router: Router,private saveService: SaveServiceService, private authService: AuthService){}
  
    async ngOnInit() {
      this.moduleComponents = this.componentService.getComponents();
      console.log('Components to attach:', this.moduleComponents);
      this.module.name = this.saveService.getModuleName();
      this.module.description = this.saveService.getModuleDescription();
      try {
        this.userData = await this.authService.getUserData();
      } catch (error) {
        console.error('Error fetching user data:', error);
        this.userData = null;
      }
    }

    setStep(step: number){
      this.currentStep = step
      this.saveService.setModuleDetails(this.module.name, this.module.description, this.module.active)
    }
  
    toggleActive(event: any): void {
      this.module.active = event.target.checked;
    }
  
    saveModule(){
      if (!this.module.name || !this.module.description) {
        this.isSuccess = false;
        this.saveMessage = "TITLE_DESC_REQUIRED";
        setTimeout(() => (this.saveMessage = undefined), 3000);
        return;
      }
  
      this.loading = true
      this.saveMessage = undefined

      this.module.components = this.moduleComponents;
  
      this.moduleService.saveModule(this.module)
        .then(()=>{
          this.module = {} as ModuleDTO
          this.isSuccess = true
          this.saveMessage = "MODULE_CREATE_SUCCESS"
        })
        .catch(()=> {
          this.isSuccess = false
          this.saveMessage = "MODULE_CREATE_FAILURE"
        })
        .finally(()=>{
          this.loading = false;
          setTimeout(()=> this.saveMessage = undefined, 3000)
        })

      this.moduleService.addModule(this.module)
      setTimeout(()=> this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/training-creation']), 1000)
    }
}
