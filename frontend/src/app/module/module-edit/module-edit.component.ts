import { Component, Input } from '@angular/core';
import { ModuleDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { ModuleService } from '../module.service';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-module-edit',
  standalone: true,
  imports: [SharedModule, RouterLink],
  templateUrl: './module-edit.component.html',
  styleUrl: './module-edit.component.css'
})

export class ModuleEditComponent {
  @Input("id") id: string =""; 
  steps: string[] = ["BASIC_SETUP", "COMPONENTS", "PREVIEW"]
  currentStep: number = 1
  module : ModuleDTO = {} as ModuleDTO
  saveMessage?: string
  isSuccess?: boolean
  loading: boolean = false;

  constructor(private moduleService: ModuleService, private router: Router){}

  ngOnInit(): void {
    this.moduleService.getSpecificModule(Number(this.id)).subscribe(
      m =>{
        this.module = m;
        console.log("Fetched module:", this.module)
      }
    )
  }

  setStep(step: number){
    this.currentStep = step
  }

  toggleActive(event: any): void {
    this.module.active = event.target.checked;
  }

  updateModule(){
    if (!this.module.name || !this.module.description) {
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
      })
      .catch(()=> {
        this.isSuccess = false
        this.saveMessage = "MODULE_UPDATE_FAILURE"
      })
      .finally(()=>{
        this.loading = false;
        setTimeout(()=> this.saveMessage = undefined, 3000)
        console.log("navigating to training " + this.module.trainingID)
        this.router.navigate([`/admin/edit-training/${this.module.trainingID}`])
      })
  }
}
