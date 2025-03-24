import { Component, Input, OnInit } from '@angular/core';
import { Training } from '../../types';
import { TrainingService } from '../training.service';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { ModulelistComponent } from "../../module/modulelist/modulelist.component";
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-trainingdetail',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, ModulelistComponent, SharedModule, CommonModule],
  templateUrl: './trainingdetail.component.html',
  styleUrl: './trainingdetail.component.css'
})
export class TrainingdetailComponent implements OnInit {
  @Input("id") id: number = 0;
  training?: Training;
  userData: any = [];

  constructor(private service: TrainingService, private authService: AuthService) {}

  async ngOnInit(): Promise<void> {
    this.userData = await this.authService.getUserData();
    this.service.getTrainingById(this.id)
      .then((training) => {
        this.training = training;
      })
      .catch((error) => {
        console.error("Error fetching training details:", error);
        this.userData = null;
      });
  }
}
