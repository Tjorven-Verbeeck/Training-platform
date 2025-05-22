import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { ModuleDTO, Training } from '../../types';
import { ModuleService } from '../../module/module.service';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';
import { TranslateService } from '@ngx-translate/core';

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
  @Input() trainingModules?: ModuleDTO[] = [];
  modules: ModuleDTO[] = [];
  userData: any = [];

  constructor(private service: ModuleService, private authService: AuthService, private translate: TranslateService) {  }

  ngOnInit(){
    this.fetchModules();
  }

  async ngOnChanges(changes: SimpleChanges): Promise<void> {
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  
    if ((changes['training'] && changes['training'].currentValue) || 
        (changes['language'] && !changes['language'].firstChange)||
        (changes['trainingModules'] && changes['trainingModules'].currentValue) ) {
      this.fetchModules();
    }
  }
  
  private fetchModules() {
    if (this.trainingModules){
      this.modules = this.trainingModules.map(module => this.translateModule(module)) || [];
    }
  
    const isAdmin = this.userData.role === "Administrator" || this.userData.role === "Support";

    if(isAdmin && this.training?.id){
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
    }else if (this.training?.id){
      this.service.getActiveTrainingModules(this.training.id).subscribe(
        p =>{ this.modules = p
          this.modules.forEach(element => {
        console.log(element.progress)
        console.log(element.time)
      });
        }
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
    const formData = new FormData();
    formData.append(
      "module",
      new Blob([JSON.stringify(module)], { type: "application/json" })
    );
    
    this.service.updateModule(formData).catch(err => {
      console.error("Failed to save question amount", err);
    });
  }
  
  getTimeAgo(dateString: string): string {
    if (!dateString) return "wrong";
  
    const time = new Date(dateString).getTime();
    const now = Date.now();
    const diffMs = now - time;
  
    const seconds = Math.floor(diffMs / 1000);
    const minutes = Math.floor(seconds / 60);
    const hours = Math.floor(minutes / 60);
    const days = Math.floor(hours / 24);
  
    let timeAgoText = '';
  
    if (days > 0) {
      const key = days === 1 ? 'TIME_AGO.DAY' : 'TIME_AGO.DAYS';
      timeAgoText = this.translate.instant(key, { count: days });
    } else if (hours > 0) {
      const key = hours === 1 ? 'TIME_AGO.HOUR' : 'TIME_AGO.HOURS';
      timeAgoText = this.translate.instant(key, { count: hours });
    } else if (minutes > 0) {
      const key = minutes === 1 ? 'TIME_AGO.MINUTE' : 'TIME_AGO.MINUTES';
      timeAgoText = this.translate.instant(key, { count: minutes });
    } else {
      timeAgoText = this.translate.instant('TIME_AGO.JUST_NOW');
    }
  
    const lastAccessed = this.translate.instant('LAST_ACCESSED'); 
    return `${lastAccessed} ${timeAgoText}`;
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
