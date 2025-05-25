import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { SkipperService } from '../skipper.service';
import { Assignment, SkipperDTO, Training } from '../../types';
import { AuthService } from '../../auth/auth.service';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';
import { TrainingService } from '../../training/training.service';

@Component({
  selector: 'app-skipperassignmentbulk',
  standalone: true,
  templateUrl: './skipperassignmentbulk.component.html',
  styleUrl: './skipperassignmentbulk.component.css',
  imports: [CommonModule, SharedModule]
})
export class SkipperassignmentbulkComponent implements OnInit {
  skippers: SkipperDTO[] = [];
  visibleUser: string = '';
  userData: any = [];
  isConfirmOpen = false;
  selectedItemId?: number;
  selectedItemName?: string;
  products: any = ['All'];
  showSkippers: SkipperDTO[] | undefined;
  searchText: string = '';
  selectedSkippers: SkipperDTO[] = [];
  trainingId: string = '';
  assigned: Assignment[] | undefined;
  trainingName: string = '';

  constructor(
    private trainingService: TrainingService,
    private authService: AuthService,
    private skipperService: SkipperService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  async ngOnInit() {
    try {
      this.trainingId = this.route.snapshot.paramMap.get('trainingId') || '';
      this.fetchSkippers();
      this.skipperService.getAllUserForTraining(this.trainingId).subscribe(p=>{
        this.assigned = p
      })
      this.userData = await this.authService.getUserData();
      this.products = this.products.concat(this.userData.products);
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  fetchSkippers(): void {
    this.skipperService.getAllSkipper().subscribe(p => {
      this.skippers = p;
      this.applyFilter();
    });
  }

  applyCombinedFilter() {
    const keyword = this.searchText?.toLowerCase() || '';

    this.showSkippers = this.skippers?.filter(skipper => {
      const fullName = `${skipper.firstname} + ${skipper.lastname}`.toLowerCase();
      const userName = `${skipper.username}`.toLowerCase();
      const shipName = `${skipper.shipname}`.toLowerCase();
      const products = `${skipper.products}`.toLowerCase();
      return fullName.includes(keyword) || userName.includes(keyword) || shipName.includes(keyword) || products.includes(keyword);
    }) || [];
  }

  selectAllSkippers() {
    for (const showSkipper of this.showSkippers!) {
      if (!this.isAssigned(showSkipper)) {
        let selectedCheck = false;
        for (const selectedSkipper of this.selectedSkippers) {
          if (showSkipper === selectedSkipper) {
            selectedCheck = true;
            break;
          }
        }
        if (!selectedCheck) {
          this.toggleSkipperSelection(showSkipper);
        }
      }
    }
  }


  deselectAllSkippers(){
    [...this.selectedSkippers].forEach(selectedSkipper => {
      for (const showSkipper of this.showSkippers!) {
        if (selectedSkipper == showSkipper){
          this.toggleSkipperSelection(selectedSkipper);
          break;
        }
      };
    });
  }

  onSearchChange() {
    this.applyCombinedFilter();
  }

  applyFilter() {
    this.applyCombinedFilter();
  }

  toggleSkipperSelection(skipper: SkipperDTO) {
    const index = this.selectedSkippers.findIndex(s => s.userId === skipper.userId);
    if (index === -1) {
      this.selectedSkippers.push(skipper);
    } else {
      this.selectedSkippers.splice(index, 1);
    }
  }

  isSelected(skipper: SkipperDTO): boolean {
    return this.selectedSkippers.some(s => s.userId === skipper.userId);
  }

  assignSelectedSkippers() {
    const userIds = this.selectedSkippers.map(s => s.userId);
    this.skipperService.assignSkippers(this.trainingId, userIds).subscribe(() => {
      console.log('Assigned');
      this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/training-overview']);
    });
  }

  isAssigned(skipper: SkipperDTO): boolean {
    return this.assigned?.some(a => a.skipperId === skipper.userId) ?? false;
  }
}
