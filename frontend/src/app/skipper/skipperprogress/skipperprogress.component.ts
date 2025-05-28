import { Component } from '@angular/core';
import { SkipperDTO, Training } from '../../types';
import { TrainingService } from '../../training/training.service';
import { SkipperService } from '../skipper.service';
import { AuthService } from '../../auth/auth.service';
import { RouterLink } from '@angular/router';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-skipperprogress',
  standalone: true,
  imports: [ RouterLink, SharedModule],
  templateUrl: './skipperprogress.component.html',
  styleUrl: './skipperprogress.component.css'
})
export class SkipperprogressComponent {
  skippers: SkipperDTO[] = [];
  userData: any = []
  searchText: string = '';
  showSkippers: SkipperDTO[]| undefined;
  
  constructor(private trainingService: TrainingService, private skipperService: SkipperService, private authService: AuthService) {}
  
  async ngOnInit() {
    try{
      this.userData = await this.authService.getUserData();
      this.fetchSkippers();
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
      return fullName.includes(keyword);
    }) || [];
  }

  onSearchChange() {
    this.applyCombinedFilter();
  }
        
  applyFilter() {
    this.applyCombinedFilter();
  }  
}
