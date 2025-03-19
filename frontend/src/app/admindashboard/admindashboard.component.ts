import { Component, OnInit } from '@angular/core';
import { RouterModule, RouterOutlet } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { SharedModule } from '../../shared/shared.module';
import { SaveServiceService } from '../save-service.service';
import { AuthService } from '../auth/auth.service';

@Component({
  selector: 'app-admindashboard',
  standalone: true,
  imports: [RouterOutlet, RouterModule, SharedModule],
  templateUrl: './admindashboard.component.html',
  styleUrl: './admindashboard.component.css'
})
export class AdmindashboardComponent implements OnInit{
  userData: any = [];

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

  changeLanguage(lang: string){
    this.translate.use(this.langsDict.get(lang)!)
  }
  resetTraining(){
    this.saveService.resetAll()
  }
  logout(){
this.authService.logout()
  }
  ngOnInit(): void {
    this.authService.getUserData().subscribe({
      next: (data) => {
        this.userData = data;
        console.log(data)
      },
      error: (err) => {
        console.error('Error fetching user data:', err);
      }
    });
}
}

