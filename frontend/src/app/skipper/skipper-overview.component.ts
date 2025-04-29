import { Component, OnInit } from '@angular/core';
import { SkipperService } from './skipper.service';
import { SkipperDTO, Training } from '../types';
import { ConfirmdialogComponent } from '../confirmdialog/confirmdialog.component';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { SharedModule } from '../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { TrainingService } from '../training/training.service';


@Component({
  selector: 'app-skipper-overview',
  standalone: true,
  imports: [ConfirmdialogComponent, RouterLink, RouterLinkActive, SharedModule],
  templateUrl: './skipper-overview.component.html',
  styleUrl: './skipper-overview.component.css',
})
export class SkipperComponent implements OnInit {
  
  skippers: SkipperDTO[] = [];
  userData: any = []


  
  constructor(private skipperService: SkipperService, private authService: AuthService) {}
  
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
    this.skipperService.getAllSkipper().subscribe(
      (data) => {
        this.skippers = data;
        this.skippers.forEach(s => {
          console.log(s.userId);
        });
      },
      (error) => {
        console.error('Error fetching skippers:', error);
      }
    );
  }

  

  
}
