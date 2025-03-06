import { NgClass } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { ComponentDTO } from '../../types';
import { ComponentService } from '../component.service';

@Component({
  selector: 'app-componentcreation',
  standalone: true,
  imports: [NgClass, FormsModule, RouterModule],
  templateUrl: './componentcreation.component.html',
  styleUrl: './componentcreation.component.css'
})
export class ComponentcreationComponent {
steps: string[] = ["Basic Setup", "Preview"]
    currentStep: number = 1
    component : ComponentDTO = {} as ComponentDTO
    saveMessage?: string
    isSuccess?: boolean
    loading: boolean = false;
    selectedFile?: File;
  
    constructor(private service: ComponentService, private router: Router){}
  
    setStep(step: number){
      this.currentStep = step
    }

    onFileSelected(event: any): void {
      this.selectedFile = event.target.files[0];
    }
  
    toggleActive(event: any): void {
      this.component.active = event.target.checked;
    }
  
    saveComponent(){
      if (this.component.videoPath && this.component.imagePath) {
        this.isSuccess = false;
        this.saveMessage = "You can't have video and image together in one component.";
        setTimeout(() => (this.saveMessage = undefined), 3000);
        return;
      }
  
      this.loading = true
      this.saveMessage = undefined
  
      this.service.saveComponent(this.component)
        .then(()=>{
          this.component = {} as ComponentDTO
          this.isSuccess = true
          this.saveMessage = "Component created successfully"
        })
        .catch(()=> {
          this.isSuccess = false
          this.saveMessage = "Failed to create component"
        })
        .finally(()=>{
          this.loading = false;
          setTimeout(()=> this.saveMessage = undefined, 3000)
        })

      this.service.addComponent(this.component)
      setTimeout(()=> this.router.navigate(['/admin/module-creation']), 3500)
    }
}
