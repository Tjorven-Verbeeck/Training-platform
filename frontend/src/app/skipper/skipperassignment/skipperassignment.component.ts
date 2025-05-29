import { Component, OnInit } from '@angular/core';
import { Assignment, SkipperDTO, Training } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { ActivatedRoute, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth/auth.service';
import { TrainingService } from '../../training/training.service';
import { SkipperService } from '../skipper.service';
@Component({
  selector: 'app-skipperassignment',
  standalone: true,
  imports: [SharedModule, CommonModule],
  templateUrl: './skipperassignment.component.html',
  styleUrl: './skipperassignment.component.css'
})
export class SkipperassignmentComponent implements OnInit {
  trainings: Training[] | undefined;
  visibleUser: string = "";
  userData: any = [];
  isConfirmOpen = false;
  selectedItemId?: number;
  selectedItemName?: string;
  products: any = ["All"];
  showTrainings: Training[] | undefined;
  searchText: string = '';
  selectedTrainings: any[] = [];
  userId: string = "";
  assigned: Assignment[] | undefined;
  skipperName: string = "";
  skippers: SkipperDTO[] = [];

  constructor(private trainingService: TrainingService, private authService: AuthService, private skipperService: SkipperService, private route: ActivatedRoute, private router: Router) {
  }

  async ngOnInit() {
    try {
      this.userId = this.route.snapshot.paramMap.get('userId') || '';
      this.fetchSkippers();
      this.skipperService.getAllAssignmentForUser(this.userId).subscribe(p => {
        this.assigned = p
      })
      this.userData = await this.authService.getUserData();
      this.products = this.products.concat(this.userData.products);

    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }

    this.trainingService.getActiveTrainingForUser().subscribe(
      p => {
        this.trainings = p
        this.applyFilter();
      })
  }

  fetchSkippers(): void {
    this.skipperService.getAllSkipper().subscribe(p => {
      this.skippers = p;

      this.skippers.forEach(sk => {
        if (sk.userId === this.userId) {
          this.skipperName = sk.firstname + " " + sk.lastname;
        }
      });
    });
  }

  applyCombinedFilter() {
    const keyword = this.searchText?.toLowerCase() || '';

    this.showTrainings = this.trainings?.filter(item => {
      const matchesSearch =
        item.name?.toLowerCase().includes(keyword)
      return matchesSearch;
    }) || [];
  }
  onSearchChange() {
    this.applyCombinedFilter();
  }

  applyFilter() {
    this.applyCombinedFilter();
  }

  toggleTrainingSelection(training: any) {
    const index = this.selectedTrainings.findIndex(t => t.id === training.id);
    if (index === -1) {
      this.selectedTrainings.push(training);
    } else {
      this.selectedTrainings.splice(index, 1);
    }
  }

  isSelected(training: any): boolean {
    return this.selectedTrainings.some(t => t.id === training.id);
  }

  assignSelectedTraining() {
    const trainingIds = this.selectedTrainings.map(t => t.id);
    this.skipperService.assignTrainings(this.userId, trainingIds).subscribe(() => {
      console.log("assigned");
      this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/skipper-overview']);
    });
  }

  requestExamsForSelectedTrainings() {
    const trainingIds = this.selectedTrainings.map(t => t.id);
    this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/skipper-multi-exam-request-form'], {
      queryParams: { userId: this.userId, trainingIds: trainingIds.join(',') }
    });
  }

  isAssigned(training: Training): boolean {
    return this.assigned?.some(a => a.trainingId === training.id && a.attemptsRemaining > 0) ?? false;
  }

}
