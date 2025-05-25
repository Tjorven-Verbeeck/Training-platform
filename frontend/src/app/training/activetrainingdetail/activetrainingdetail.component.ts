import { Component, Input, OnInit } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { ModulelistComponent } from '../../sharedui/modulelist/modulelist.component';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { TrainingService } from '../training.service';
import { AuthService } from '../../auth/auth.service';
import { Assignment, Training } from '../../types';
import { SkipperService } from '../../skipper/skipper.service';

@Component({
  selector: 'app-activetrainingdetail',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, ModulelistComponent, SharedModule, CommonModule],
  templateUrl: './activetrainingdetail.component.html',
  styleUrl: './activetrainingdetail.component.css'
})
export class ActivetrainingdetailComponent implements OnInit {
  @Input("id") id: number = 0;
  training?: Training;
  userData: any = [];
  completed: number = 0;
  hasRemainingAttempts: boolean = false;
  totalRemainingAttempts: number = 0;
  assignments?: Assignment[];

  constructor(private service: TrainingService, private authService: AuthService, private router: Router, private skipperService: SkipperService) { }
  async ngOnInit(): Promise<void> {
    try {
      this.userData = await this.authService.getUserData();
      this.service.getActiveTrainingById(this.id).subscribe(p => {
        this.training = p;
        console.log(this.training)
        this.skipperService.getAllAssignmentForUser(this.userData.userId).subscribe(
          p => {
            this.assignments = p
            const relevantAssignments = this.assignments.filter(assignment => assignment.trainingId === this.training?.id);
            this.totalRemainingAttempts = relevantAssignments.reduce((total, assignment) => total + assignment.attemptsRemaining, 0);
            this.hasRemainingAttempts = this.totalRemainingAttempts > 0;
          }
        )
      }
      )
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

}
