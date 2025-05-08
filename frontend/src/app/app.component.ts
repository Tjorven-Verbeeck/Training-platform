import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';


@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'frontend';

  constructor(private translateService: TranslateService) {
    const storedLang = localStorage.getItem('selectedLang') || 'en';
    this.translateService.setDefaultLang('en');
    this.translateService.use(storedLang);
  }

}
