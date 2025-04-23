import { Component, Input, OnChanges, OnInit, SimpleChange, SimpleChanges } from '@angular/core';
import { ModuleDTO, Training } from '../../types';
import { ModuleService } from '../module.service';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-modulelist',
  standalone: true,
  imports: [RouterLink, CommonModule, SharedModule],
  templateUrl: './modulelist.component.html',
  styleUrl: './modulelist.component.css'
})

export class ModulelistComponent implements OnChanges {
  @Input() editing?: boolean = false
  @Input() exam?: boolean = false
  @Input() training?: Training
  @Input() language?: String = "English"
  modules: ModuleDTO[] = [];
  userData: any = [];

  constructor(private service: ModuleService, private authService: AuthService) {

  }
  async ngOnChanges(changes: SimpleChanges): Promise<void> {
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  
    if ((changes['training'] && changes['training'].currentValue) || 
        (changes['language'] && !changes['language'].firstChange)) {
      this.fetchModules();
    }
  }
  
  private fetchModules() {
    if (!this.training?.id) return;
  
    const isAdmin = this.userData.role === "Administrator" || this.userData.role === "Support";

    if(isAdmin){
      this.service.getSpecificTrainingModules(this.training.id).subscribe(
        {
          next: (modules) => {
            this.modules = modules?.map(module => this.translateModule(module)) || [];
            console.log(this.modules);
          },
          error: () => {
            this.modules = [];
          }
        }
      )
    }else{
      this.service.getActiveTrainingModules(this.training.id).subscribe(
        p =>{ this.modules = p}
      );
    }
  }
  
  private translateModule(module: ModuleDTO): ModuleDTO {
    return {
      ...module,
      name: this.getTranslatedName(module),
      description: this.getTranslatedDescription(module),
    };
  }

  private getTranslatedName(module: ModuleDTO): string {
    return (
      (this.language === "Dutch" ? module.nameDutch :
      this.language === "French" ? module.nameFrench :
      this.language === "German" ? module.nameGerman :
      module.nameEnglish) || "Not available in this language"
    );
  }

  private getTranslatedDescription(module: ModuleDTO): string {
    return (
      (this.language === "Dutch" ? module.descriptionDutch :
      this.language === "French" ? module.descriptionFrench :
      this.language === "German" ? module.descriptionGerman :
      module.descriptionEnglish) || "Not available in this language"
    );
  }
  getModuleLink(module: any): string {
    const role = this.userData?.role?.toLowerCase();
    if (role === 'fleetmanager' || role === 'skipper') {
      return `/${role}/training/${this.training?.id}/modules/${module.id}`;
    } else {
      return `/${role}/module-detail/${module.id}`;
    }
  }
  
  saveQuestionAmount(module: ModuleDTO) {
    this.service.updateModule(module)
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
  
}
