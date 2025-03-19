import { Component, input, Input } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { SaveServiceService } from '../../save-service.service';
import { RouterModule, RouterOutlet } from '@angular/router';
import { SharedModule } from '../../../shared/shared.module';
import { DashboardsModule } from '../dashboards.module';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-shareddashboard',
  standalone: true,
  imports: [RouterOutlet, RouterModule, SharedModule, DashboardsModule],
  templateUrl: './shareddashboard.component.html',
  styleUrl: './shareddashboard.component.css'
})
export class SharedDashboardComponent {
  @Input() visibleUser: string = '';

  userRole: string = '';

  langsDict : Map<string, string> = new Map([
      ["English", "en"],
      ["French", "fr"],
      ["Dutch", "nl"],
      ["German", "de"]
    ])
  
    selectedLang: string = this.langsDict.keys().next().value!
  
    constructor(private translate: TranslateService, private saveService: SaveServiceService, private authService: AuthService){
      this.translate.setDefaultLang("en")
    }

    ngOnInit() {
      this.userRole = this.authService.isAuthenticated();
    }

    changeLanguage(lang: string){
      this.translate.use(this.langsDict.get(lang)!)
    }
    resetTraining(){
      this.saveService.resetAll()
    }
}
