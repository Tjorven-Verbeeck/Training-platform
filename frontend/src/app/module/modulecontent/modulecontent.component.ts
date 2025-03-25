import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ModuleService } from '../module.service';
import { ComponentService } from '../../component/component.service';
import { ComponentDTO, ModuleDTO } from '../../types';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-modulecontent',
  templateUrl: './modulecontent.component.html',
  styleUrls: ['./modulecontent.component.css'],
  standalone: true
})
export class ModuleContentComponent implements OnInit {
  moduleId!: number;
  components: ComponentDTO[] = [];
  loading: boolean = true;
  error: string | null = null;
  module?: ModuleDTO;
  trainingId!: number;
  modules?: ModuleDTO[];
  currentIndex!: number;
  userData: any = [];

  constructor(
    private route: ActivatedRoute,
    private moduleService: ModuleService,
    private componentService: ComponentService,
    private router: Router,
    private authService: AuthService
  ) {}

  async ngOnInit() {
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
    this.route.params.subscribe(params => {
      this.moduleId = +params['moduleId'];
      this.trainingId = +params['id'];
      this.fetchModuleComponents();
      this.fetchModule();
      this.fetchModuleData();
      this.currentIndex = 0;
    });
  }

  fetchModuleComponents(): void {
    console.log("ID IS:   ", this.moduleId)
    this.loading = true;
    this.error = null;

    this.componentService.getComponentsForSpecificModule(this.moduleId).subscribe({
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

    this.moduleService.getSpecificTrainingModules(this.trainingId).subscribe({
      next: (modules: ModuleDTO[]) => {
        this.modules = modules;
        console.log("ALL THE MODULES: ", modules);
      }
    });
  }

  goBack(): void {
    this.router.navigate([`skipper/training/${this.trainingId}/modules`]);
  }

  goToNextModule(): void {
    this.currentIndex = this.modules!.findIndex(m => m.id === this.moduleId);
    const nextModule = this.modules![this.currentIndex + 1];
    if (nextModule) {
      this.router.navigate([`${this.userData.role.toLowerCase()}/training/${this.trainingId}/module/${nextModule.id}`]);
    }
    console.log("NEXTMODULE going TO === ", nextModule);
    console.log("WITH LINK PATH === ", `${this.userData.role.toLowerCase()}/training/${this.trainingId}/module/${nextModule.id}`);
  }
}
