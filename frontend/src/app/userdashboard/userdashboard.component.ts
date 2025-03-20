import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterModule } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { SharedModule } from '../../shared/shared.module';

@Component({
  selector: 'app-userdashboard',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule, SharedModule],
  templateUrl: './userdashboard.component.html',
  styleUrls: ['./userdashboard.component.css']
})
export class UserDashboardComponent {

  langsDict: Map<string, string> = new Map([
    ["English", "en"],
    ["French", "fr"],
    ["Dutch", "nl"],
    ["German", "de"]
  ]);

  selectedLang: string = this.langsDict.keys().next().value!;

  constructor(private translate: TranslateService) {
    this.translate.setDefaultLang("en");
  }

  changeLanguage(lang: string) {
    this.translate.use(this.langsDict.get(lang)!);
  }
}
