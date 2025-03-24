import { Component, Input, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { SaveServiceService } from '../../save-service.service';
import { RouterModule, RouterOutlet } from '@angular/router';
import { SharedModule } from '../../../shared/shared.module';
import { AuthService } from '../../auth/auth.service';
import { TrainingService } from '../../training/training.service';

@Component({
  selector: 'app-shareddashboard',
  standalone: true,
  imports: [RouterOutlet, RouterModule, SharedModule],
  templateUrl: './shareddashboard.component.html',
  styleUrls: ['./shareddashboard.component.css']
})
export class SharedDashboardComponent implements OnInit {
  userData: any = [];
  @Input() visibleUser: string = '';

  langsDict: Map<string, string> = new Map([
    ["English", "en"],
    ["French", "fr"],
    ["Dutch", "nl"],
    ["German", "de"]
  ]);

  selectedLang: string = 'en';  // Default to 'en'

  constructor(
    private translate: TranslateService,
    private saveService: SaveServiceService,
    private authService: AuthService,
    private trainingService: TrainingService
  ) {
    this.translate.setDefaultLang('en'); // Set default language to English
  }

  async ngOnInit() {
    // Fetch user data
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }

    // Initialize the selected language from localStorage or default to 'en'
    const storedLang = localStorage.getItem('selectedLang') || 'en';
    this.selectedLang = storedLang;  // Update selectedLang from storage
    this.translate.use(this.selectedLang);  // Apply the language to the translation service

    // Subscribe to language changes in the TrainingService and reload the training data when the language changes
    this.trainingService.languageChanged.subscribe(lang => {
      this.translate.use(lang);  // Use the new language in TranslateService
      this.selectedLang = lang;  // Update the selected language in the component
      this.reloadTrainingData(lang);  // Reload training data in the new language
    });
  }

  changeLanguage(lang: string) {
    const languageCode = this.langsDict.get(lang) || 'en';  // Default to 'en' if not found
    this.trainingService.updateLanguage(languageCode);  // Update the language globally in the service

    // Update selectedLang to reflect the new language
    this.selectedLang = languageCode;
  }

  reloadTrainingData(language: string) {
    this.trainingService.getActiveTrainingForUser().subscribe(
      (trainings) => {
        console.log('Training data updated in new language:', trainings);
      },
      (error) => {
        console.error('Error fetching training data in new language:', error);
      }
    );
  }

  resetTraining() {
    this.saveService.resetAll();
  }

  logout() {
    this.authService.logout();
  }
}
