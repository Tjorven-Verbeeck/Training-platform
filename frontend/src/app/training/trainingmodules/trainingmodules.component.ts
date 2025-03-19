import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { TrainingService } from '../training.service';
import { ModuleDTO, Training } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { TrainingdetailComponent } from '../trainingdetail/trainingdetail.component';
import { ModulelistComponent } from "../../module/modulelist/modulelist.component";
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-training-modules',
  templateUrl: './trainingmodules.component.html',
  styleUrls: ['./trainingmodules.component.css'],
  imports: [
    CommonModule,
    SharedModule
],
  standalone: true
})

export class TrainingModulesComponent implements OnInit {
  trainingId!: number;
  modules: ModuleDTO[] = [];
  loading: boolean = true;
  error: string | null = null;
  training?: Training;

  constructor(
    private trainingService: TrainingService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.trainingId = +params['id']; 
      this.fetchModules();
      this.trainingService.getTraining(this.trainingId).subscribe(p=>{
        this.training = p;
      })
    });
  }

  fetchModules(): void {
    this.loading = true;
    this.error = null;

    this.trainingService.getModulesForTraining(this.trainingId).subscribe({
      next: (modules: ModuleDTO[]) => {
        this.modules = modules;
        this.loading = false;
      },
      error: (err: Error) => {
        this.error = 'Error fetching modules:';
        this.loading = false;
        console.log(this.error + err);
      }
    });
  }
}
