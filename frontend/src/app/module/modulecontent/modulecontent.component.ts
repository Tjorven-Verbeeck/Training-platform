import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ModuleService } from '../module.service';
import { ComponentService } from '../../component/component.service';
import { ComponentDTO, ModuleDTO } from '../../types';
import { AuthService } from '../../auth/auth.service';
import { TrainingService } from '../../training/training.service';
import { SharedModule } from '../../../shared/shared.module';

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
    private trainingService: TrainingService
  ) {}

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('ModuleContent: Error fetching user data:', error);
      this.userData = null;
    }

    
    this.selectedLang = localStorage.getItem('selectedLang') || 'en';
    console.log('ModuleContent: initial language:', this.selectedLang);

    
    this.languageSubscription = this.trainingService.languageChanged.subscribe(lang => {
      console.log('ModuleContent: languageChanged event received with language code:', lang);
      if (this.selectedLang !== lang) {
        this.selectedLang = lang;
        console.log('ModuleContent: updated selectedLang to:', this.selectedLang);
        this.updateModuleContentLanguage();
      }
    });

    
    this.route.params.subscribe(params => {
      this.moduleId = +params['moduleId'];
      this.trainingId = +params['id'];
      console.log('ModuleContent: route params changed. moduleId:', this.moduleId, 'trainingId:', this.trainingId);
      this.fetchModule();
      this.fetchModuleData();
      this.fetchModuleComponents();
      this.currentIndex = 0;
    });
  }

  ngOnDestroy() {
    if (this.languageSubscription) {
      this.languageSubscription.unsubscribe();
      console.log('ModuleContent: unsubscribed from languageChanged');
    }
  }

  updateModuleContentLanguage() {
    console.log('ModuleContent: updating module content language to:', this.selectedLang);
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
    console.log('ModuleContent: moduleName evaluated as:', name);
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
    console.log('ModuleContent: moduleDescription evaluated as:', description);
    return description;
  }

  fetchModuleComponents(): void {
    console.log('ModuleContent: fetching components for module ID:', this.moduleId);
    this.loading = true;
    this.error = null;

    this.componentService.getActiveComponentsForSpecificModule(this.moduleId).subscribe({
      next: (components: ComponentDTO[]) => {
        this.components = components;
        console.log('ModuleContent: fetched components:', this.components);
        this.loading = false;
      },
      error: (err: any) => {
        this.error = 'Error fetching components.';
        this.loading = false;
        console.error('ModuleContent: error fetching components:', err);
      }
    });
  }

  fetchModule(): void {
    console.log('ModuleContent: fetching module for ID:', this.moduleId, 'with language:', this.selectedLang);

    this.moduleService.getSpecificModule(this.moduleId).subscribe({
      next: (module: ModuleDTO) => {
        this.module = module;
        console.log(`ModuleContent: fetched module for language ${this.selectedLang}:`, this.module);
        this.loading = false;
      },
      error: (err: any) => {
        this.error = 'Error fetching module.';
        this.loading = false;
        console.error('ModuleContent: error fetching module:', err);
      }
    });
  }

  fetchModuleData(): void {
    console.log('ModuleContent: fetching training modules for training ID:', this.trainingId);
    this.loading = true;
    this.error = null;

    this.moduleService.getSpecificTrainingModules(this.trainingId).subscribe(p => {
      this.modules = p ?? [];
      console.log('ModuleContent: fetched training modules:', this.modules);
      this.loading = false;
    });
  }

  goBack(): void {
    console.log('ModuleContent: navigating back to training modules.');
    this.router.navigate([`${this.userData.role.toLowerCase()}/training-detail/${this.trainingId}`]);
  }

  goToNextModule(): void {
    this.currentIndex = this.modules!.findIndex(m => m.id === this.moduleId);
    const nextModule = this.modules![this.currentIndex + 1];
    if (nextModule) {
      console.log('ModuleContent: navigating to next module:', nextModule);
      this.router.navigate([`${this.userData.role.toLowerCase()}/training/${this.trainingId}/module/${nextModule.id}`]);
    }
  }
}
