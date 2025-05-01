import { Component, Input, OnInit } from '@angular/core';
import { Training } from '../../types';
import { TrainingService } from '../training.service';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { ModulelistComponent } from "../../sharedui/modulelist/modulelist.component";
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
  showTraining: Partial<Training> = {};;
  userData: any = [];
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';

  constructor(private service: TrainingService, private authService: AuthService){}

  setLanguage(language: string) {
    this.currentLanguage = language;
    if (!this.training) return; 

    
    if (this.currentLanguage === "English") {
      this.showTraining.name = this.training.nameEnglish ?? "no english name";
      this.showTraining.description = this.training.descriptionEnglish ?? "no english description";
    } else if (this.currentLanguage === "Dutch") {
      this.showTraining.name = this.training.nameDutch ?? "no dutch name";
      this.showTraining.description = this.training.descriptionDutch ?? "no dutch description";
    } else if (this.currentLanguage === "French") {
      this.showTraining.name = this.training.nameFrench ?? "no french name";
      this.showTraining.description = this.training.descriptionFrench ?? "no french description";
    } else if (this.currentLanguage === "German") {
      this.showTraining.name = this.training.nameGerman ?? "no german name";
      this.showTraining.description = this.training.descriptionGerman ?? "no german description";
    }
    
  }

  async ngOnInit(): Promise<void> {
    try{
    this.userData = await this.authService.getUserData();
    this.service.getTraining(this.id).then((training)=>{
      this.training = training;
    })
  } catch (error) {
    console.error('Error fetching user data:', error);
    this.userData = null;
  }
  }
}
