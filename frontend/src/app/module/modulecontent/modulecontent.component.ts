import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ModuleService } from '../module.service';
import { ComponentService } from '../../component/component.service';
import { ComponentDTO, ModuleDTO } from '../../types';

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

  constructor(
    private route: ActivatedRoute,
    private moduleService: ModuleService,
    private componentService: ComponentService
  ) {}

  ngOnInit(): void {
    // Get the module ID from the route parameters
    this.route.params.subscribe(params => {
      this.moduleId = +params['moduleId'];
      this.fetchModuleComponents();
      this.fetchModule();
    });
  }

  fetchModuleComponents(): void {
    console.log("ID IS:   ", this.moduleId)
    this.loading = true;
    this.error = null;

    // Fetch the components for this specific module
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
}
