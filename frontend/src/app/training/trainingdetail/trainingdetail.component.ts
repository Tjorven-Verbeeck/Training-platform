import { Component, Input, OnInit } from '@angular/core';
import { Training } from '../../types';
import { TrainingService } from '../training.service';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { ModulelistComponent } from "../../sharedui/modulelist/modulelist.component";
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';
import { AuthService } from '../../auth/auth.service';
import { LanguageselectbuttonsComponent } from "../../sharedui/languageselectbuttons/languageselectbuttons.component";
import { LanguageService } from '../../language.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-trainingdetail',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, ModulelistComponent, SharedModule, CommonModule, LanguageselectbuttonsComponent],
  templateUrl: './trainingdetail.component.html',
  styleUrl: './trainingdetail.component.css'
})

export class TrainingdetailComponent implements OnInit {
  @Input("id") id: number = 0;
  training?: Training;
  showTraining: Partial<Training> = {};;
  userData: any = [];

  private languageSub?: Subscription;

  constructor(private service: TrainingService, private authService: AuthService, private languageService: LanguageService){}

  async ngOnInit(): Promise<void> {
    this.languageSub = this.languageService.language$.subscribe(() => {
      this.updateShowTraining();
    });
    try{
      this.userData = await this.authService.getUserData();
      this.service.getTraining(this.id).then((training)=>{
        this.training = training;
        this.showTraining.name = this.training.nameEnglish ?? "no english name";
        this.showTraining.description = this.training.descriptionEnglish ?? "no english description"
      })
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  ngOnDestroy(): void {
    this.languageSub?.unsubscribe();
  }

  updateShowTraining() {
    if (!this.training) return; 
    
    if (this.currentLanguage === "English") {
      this.showTraining.name = this.getValue(this.training.nameEnglish);
      this.showTraining.description = this.getValue(this.training.descriptionEnglish);
    } else if (this.currentLanguage === "Dutch") {
      this.showTraining.name = this.getValue(this.training.nameDutch);
      this.showTraining.description = this.getValue(this.training.descriptionDutch);
    } else if (this.currentLanguage === "French") {
      this.showTraining.name = this.getValue(this.training.nameFrench);
      this.showTraining.description = this.getValue(this.training.descriptionFrench);
    } else if (this.currentLanguage === "German") {
      this.showTraining.name = this.getValue(this.training.nameGerman);
      this.showTraining.description = this.getValue(this.training.descriptionGerman);
    }
  }

  private getValue(value: string | null | undefined): string {
    return value && value.trim() !== "" ? value : "Not available in this language";
  }

  get currentLanguage(): string {
    return this.languageService.currentLanguage;
  } 
}
