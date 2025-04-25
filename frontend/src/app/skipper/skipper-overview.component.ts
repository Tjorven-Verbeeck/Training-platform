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
    const storedLang = localStorage.getItem('selectedLang') || 'en';
    //this.translate.use(storedLang);
    console.log('Language used in Skipper:', storedLang);
  }
  
  fetchSkippers(): void {
    this.skipperService.getAllSkipper().subscribe(
      (data) => {
        this.skippers = data;
        this.skippers.forEach(element => {
          console.log(element.trainings.length == 0);
          console.log(element.id);
        });
        console.log("==============\n"+this.skippers[2].role);
      },
      (error) => {
        console.error('Error fetching skippers:', error);
      }
    );
  }
}
