import { Component, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { SaveServiceService } from '../../save-service.service';
import { Router, RouterModule, RouterOutlet } from '@angular/router';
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

  langsDict: Map<string, string> = new Map([
    ['English', 'en'],
    ['French', 'fr'],
    ['Dutch', 'nl'],
    ['German', 'de']
  ]);

  selectedLang: string = 'English';  

  constructor(
    private translate: TranslateService,
    private saveService: SaveServiceService,
    private authService: AuthService,
    private trainingService: TrainingService,
    private router: Router
  ) {
    this.translate.setDefaultLang('en'); 
  }

  async ngOnInit() {
    
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }

    const storedLang = localStorage.getItem('selectedLang') || 'en';
    this.selectedLang = this.getLanguageName(storedLang);  
    this.translate.use(storedLang);  

    this.trainingService.languageChanged.subscribe(lang => {
      this.translate.use(lang);  
      this.selectedLang = this.getLanguageName(lang);  
      localStorage.setItem('selectedLang', lang);  
    });
  }

  getLanguageName(langCode: string): string {
    for (let [lang, code] of this.langsDict) {
      if (code === langCode) {
        return lang;
      }
    }
    return 'English';  
  }

  changeLanguage(lang: string) {
    const languageCode = this.langsDict.get(lang) || 'en';
    this.trainingService.updateLanguage(languageCode);
    this.selectedLang = lang;  
    localStorage.setItem('selectedLang', languageCode);  
  }

  resetTraining() {
    this.saveService.resetAll();
  }

  isOverviewRouteActive(): boolean {
    const url = this.router.url;
    return url.includes('/training-overview') || url.includes('/training-detail') || url.includes('/module-detail');
  }

  isCreateRouteActive(): boolean {
    const url = this.router.url;
    return url.includes('/training-creation') || url.includes('/module-creation') || url.includes('/component-creation');
  }

  isShowSkipperRouteActive(){
    const url = this.router.url;
    return url.includes('/skipper-overview') || url.includes('/bulk-assign') || url.includes('/assign');
  }

  logout() {
    this.authService.logout();
  }
}
