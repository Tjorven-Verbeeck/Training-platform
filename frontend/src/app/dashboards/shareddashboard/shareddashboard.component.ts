import { Component, input, Input } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { SaveServiceService } from '../../save-service.service';
import { RouterModule, RouterOutlet } from '@angular/router';
import { SharedModule } from '../../../shared/shared.module';
import { DashboardsModule } from '../dashboards.module';

@Component({
  selector: 'app-shareddashboard',
  standalone: true,
  imports: [RouterOutlet, RouterModule, SharedModule, DashboardsModule],
  templateUrl: './shareddashboard.component.html',
  styleUrl: './shareddashboard.component.css'
})
export class SharedDashboardComponent {
  @Input() firstLetter: string = '';
  @Input() visibleUser: string = '';
  @Input() actualUser: string = '';

  langsDict : Map<string, string> = new Map([
      ["English", "en"],
      ["French", "fr"],
      ["Dutch", "nl"],
      ["German", "de"]
    ])
  
    selectedLang: string = this.langsDict.keys().next().value!
  
    constructor(private translate: TranslateService, private saveService: SaveServiceService){
      this.translate.setDefaultLang("en")
    }

    changeLanguage(lang: string){
      this.translate.use(this.langsDict.get(lang)!)
    }
    resetTraining(){
      this.saveService.resetAll()
    }
}
