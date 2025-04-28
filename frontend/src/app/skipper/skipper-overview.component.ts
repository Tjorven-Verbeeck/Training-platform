import { Component, OnInit } from '@angular/core';
import { SkipperService } from './skipper.service';
import { SkipperDTO } from '../types';
import { ConfirmdialogComponent } from '../confirmdialog/confirmdialog.component';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { SharedModule } from '../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-skipper-overview',
  standalone: true,
  imports: [ConfirmdialogComponent, RouterLink, RouterLinkActive, TranslateModule],
  templateUrl: './skipper-overview.component.html',
  styleUrl: './skipper-overview.component.css',
})
export class SkipperComponent implements OnInit {
  
  skippers: SkipperDTO[] = [];
  
  constructor(private skipperService: SkipperService, private authService: AuthService, private translate : TranslateService) {}
  
  async ngOnInit() {
    this.fetchSkippers();
  }
  
  fetchSkippers(): void {
    this.skipperService.getAllSkipper().subscribe(
      (data) => {
        this.skippers = data;
        this.skippers.forEach(s => {
          console.log(s.id);
        });
      },
      (error) => {
        console.error('Error fetching skippers:', error);
      }
    );
  }
  openAssignTrainingModal(skipper: SkipperDTO) {
    console.log('Assigning training to:', skipper);
    // Here, you would open your modal and pass the skipper
  }
  
}
