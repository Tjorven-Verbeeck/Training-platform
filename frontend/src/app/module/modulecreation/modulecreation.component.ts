import { Component } from '@angular/core';
import { ModuleDTO } from '../../types';
import { ModuleService } from '../module.service';
import { NgClass } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Router } from '@angular/router';

@Component({
  selector: 'app-modulecreation',
  standalone: true,
  imports: [NgClass, FormsModule, RouterModule],
  templateUrl: './modulecreation.component.html',
  styleUrl: './modulecreation.component.css'
})
export class ModulecreationComponent {
  steps: string[] = ["Basic Setup", "Components", "Preview"]
    currentStep: number = 1
    module : ModuleDTO = {} as ModuleDTO
    saveMessage?: string
    isSuccess?: boolean
    loading: boolean = false;
  
    constructor(private service: ModuleService, private router: Router){}
  
    setStep(step: number){
      this.currentStep = step
    }
  
    toggleActive(event: any): void {
      this.module.active = event.target.checked;
    }
  
    saveModule(){
      if (!this.module.name || !this.module.description) {
        this.isSuccess = false;
        this.saveMessage = "Title and description are required.";
        setTimeout(() => (this.saveMessage = undefined), 3000);
        return;
      }
  
      this.loading = true
      this.saveMessage = undefined
  
      this.service.saveModule(this.module)
        .then(()=>{
          this.module = {} as ModuleDTO
          this.isSuccess = true
          this.saveMessage = "module created successfully"
        })
        .catch(()=> {
          this.isSuccess = false
          this.saveMessage = "Failed to create module"
        })
        .finally(()=>{
          this.loading = false;
          setTimeout(()=> this.saveMessage = undefined, 3000)
        })

      this.service.addModule(this.module)
      setTimeout(()=> this.router.navigate(['/admin/training-creation']), 3500)
    }
}
