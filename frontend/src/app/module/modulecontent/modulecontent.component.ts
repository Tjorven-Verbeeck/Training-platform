import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ModuleService } from '../module.service';
import { ComponentService } from '../../component/component.service';
import { ComponentDTO, ModuleDTO } from '../../types';
import { AuthService } from '../../auth/auth.service';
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
  selectedLang: string = 'en'; // Default to English

  constructor(
    private route: ActivatedRoute,
    private moduleService: ModuleService,
    private componentService: ComponentService,
    private router: Router,
    private authService: AuthService,
    private cdr: ChangeDetectorRef // Inject ChangeDetectorRef
  ) {}

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }

    // Load initial language setting
    this.selectedLang = localStorage.getItem('selectedLang') || 'en';

    this.route.params.subscribe(params => {
      this.moduleId = +params['moduleId'];
      this.trainingId = +params['id'];
      
      this.fetchModule();
      this.fetchModuleData();
      this.fetchModuleComponents();
      this.currentIndex = 0;
    });

    // Listen for language changes in localStorage
    window.addEventListener('storage', this.handleLanguageChange);
  }

  ngOnDestroy() {
    // Remove event listener when component is destroyed
    window.removeEventListener('storage', this.handleLanguageChange);
  }

  handleLanguageChange = (event: StorageEvent) => {
    if (event.key === 'selectedLang') {
      this.selectedLang = event.newValue || 'en';
      this.cdr.detectChanges(); // Force Angular to update UI
    }
  };

  get moduleName(): string {
    if (!this.module) return '';

    const langMap: { [key: string]: string } = {
      en: 'nameEnglish',
      nl: 'nameDutch',
      fr: 'nameFrench',
      de: 'nameGerman'
    };

    return this.module[langMap[this.selectedLang]] || this.module.nameEnglish; // Fallback to English
  }

  get moduleDescription(): string {
    if (!this.module) return '';

    const langMap: { [key: string]: string } = {
      en: 'descriptionEnglish',
      nl: 'descriptionDutch',
      fr: 'descriptionFrench',
      de: 'descriptionGerman'
    };

    return this.module[langMap[this.selectedLang]] || this.module.descriptionEnglish; // Fallback to English
  }

  fetchModuleComponents(): void {
    console.log("ID IS:   ", this.moduleId)
    this.loading = true;
    this.error = null;

    this.componentService.getActiveComponentsForSpecificModule(this.moduleId).subscribe({
      next: (components: ComponentDTO[]) => {
        this.components = components;
        console.log('Fetched components:', this.components);
        this.loading = false;
      },
      error: (err: any) => {
        this.error = 'Error fetching components.';
        this.loading = false;
        console.error('Error:', err);
      }
    });
  }

  fetchModule(): void {
    this.moduleService.getSpecificModule(this.moduleId).subscribe({
      next: (module: ModuleDTO) => {
        this.module = module;
        console.log('Fetched module:', this.module);
        this.loading = false;
      },
      error: (err: any) => {
        this.error = 'Error fetching module.';
        this.loading = false;
        console.error('Error:', err);
      }
    });
  }

  fetchModuleData(): void {
    this.loading = true;
    this.error = null;
  
    this.moduleService.getSpecificTrainingModules(this.trainingId).subscribe(p =>{
        this.modules = p ?? []; 
        this.loading = false;
      
    });
  }

  goBack(): void {
    this.router.navigate([`${this.userData.role.toLowerCase()}/training/${this.trainingId}/modules`]);
  }

  goToNextModule(): void {
    this.currentIndex = this.modules!.findIndex(m => m.id === this.moduleId);
    const nextModule = this.modules![this.currentIndex + 1];
    if (nextModule) {
      this.router.navigate([`${this.userData.role.toLowerCase()}/training/${this.trainingId}/module/${nextModule.id}`]);
    }
  }
}
