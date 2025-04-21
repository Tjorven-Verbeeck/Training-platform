import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ModuleService } from '../module.service';
import { ComponentService } from '../../component/component.service';
import { ComponentDTO, ModuleDTO } from '../../types';
import { AuthService } from '../../auth/auth.service';
import { TrainingService } from '../../training/training.service';
import { SharedModule } from '../../../shared/shared.module';
import { ProgressService } from '../../progress.service';

@Component({
  selector: 'app-modulecontent',
  templateUrl: './modulecontent.component.html',
  imports: [SharedModule],
  styleUrls: ['./modulecontent.component.css'],
  standalone: true
})
export class ModuleContentComponent implements OnInit, OnDestroy {
  moduleId!: number;
  components: ComponentDTO[] = [];
  loading: boolean = true;
  error: string | null = null;
  module?: ModuleDTO;
  trainingId!: number;
  modules: ModuleDTO[] = [];
  currentIndex!: number;
  userData: any = [];
  selectedLang: string = 'en'; 
  private languageSubscription: any;

  constructor(
    private route: ActivatedRoute,
    private moduleService: ModuleService,
    private componentService: ComponentService,
    private router: Router,
    private authService: AuthService,
    private trainingService: TrainingService,
    private progressService: ProgressService
  ) {}

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      
      this.userData = null;
    }

    
    this.selectedLang = localStorage.getItem('selectedLang') || 'en';
    

    
    this.languageSubscription = this.trainingService.languageChanged.subscribe(lang => {
      
      if (this.selectedLang !== lang) {
        this.selectedLang = lang;
        
        this.updateModuleContentLanguage();
      }
    });

    
    this.route.params.subscribe(params => {
      this.moduleId = +params['moduleId'];
      this.trainingId = +params['id'];
      
      this.fetchModule();
      this.fetchModuleData();
      this.fetchModuleComponents();
      this.currentIndex = 0;
    });
  }

  ngOnDestroy() {
    if (this.languageSubscription) {
      this.languageSubscription.unsubscribe();
      
    }
  }

  updateModuleContentLanguage() {
    
        this.fetchModule();
    this.fetchModuleComponents();
  }

  get moduleName(): string {
    if (!this.module) return '';

    const langMap: { [key: string]: string } = {
      en: 'nameEnglish',
      nl: 'nameDutch',
      fr: 'nameFrench',
      de: 'nameGerman'
    };

    const name = this.module[langMap[this.selectedLang]] || this.module.nameEnglish;
    
    return name;
  }

  get moduleDescription(): string {
    if (!this.module) return '';

    const langMap: { [key: string]: string } = {
      en: 'descriptionEnglish',
      nl: 'descriptionDutch',
      fr: 'descriptionFrench',
      de: 'descriptionGerman'
    };

    const description = this.module[langMap[this.selectedLang]] || this.module.descriptionEnglish;
    
    return description;
  }

  fetchModuleComponents(): void {
    
    this.loading = true;
    this.error = null;

    this.componentService.getActiveComponentsForSpecificModule(this.moduleId).subscribe({
      next: (components: ComponentDTO[]) => {
        this.components = components;
        
        this.loading = false;
      },
      error: (err: any) => {
        this.error = 'Error fetching components.';
        this.loading = false;
        
      }
    });
  }

  fetchModule(): void {
    
    this.moduleService.getSpecificModule(this.moduleId).subscribe({
      next: (module: ModuleDTO) => {
        this.module = module;
        
        this.loading = false;
      },
      error: (err: any) => {
        this.error = 'Error fetching module.';
        this.loading = false;
        
      }
    });
  }

  fetchModuleData(): void {
    
    this.loading = true;
    this.error = null;

    this.moduleService.getSpecificTrainingModules(this.trainingId).subscribe(p => {
      this.modules = p ?? [];
      
      this.loading = false;
    });
  }

  goBack(): void {
    
    this.router.navigate([`${this.userData.role.toLowerCase()}/training-detail/${this.trainingId}`]);
  }

  goToNextModule(): void {
    this.currentIndex = this.modules!.findIndex(m => m.id === this.moduleId);
    const nextModule = this.modules![this.currentIndex + 1];
  
    if (nextModule) {
      console.log('ModuleContent: navigating to next module:', nextModule.id, this.trainingId);
      this.router.navigate([`${this.userData.role.toLowerCase()}/training/${this.trainingId}/modules/${nextModule.id}`]);
    } else {
      console.log('ModuleContent: No more modules. Redirecting to training detail page.');
      this.router.navigate([`${this.userData.role.toLowerCase()}/training-detail/${this.trainingId}`]);
    }
  }

  toggleComponent(event: Event, component: ComponentDTO): void {
    const input = event.target as HTMLInputElement;
    component.progress = input.checked;

    this.progressService.update(component.id, component.progress).subscribe(() => {
      console.log('Progress updated');
    });
  }
  
}
