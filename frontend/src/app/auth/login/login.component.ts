import { Component } from '@angular/core';
import { AuthService } from '../auth.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslatePipe],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  langsDict: Map<string, string> = new Map([
    ['English', 'en'],
    ['French', 'fr'],
    ['Dutch', 'nl'],
    ['German', 'de']
  ]);

  selectedLang: string = '';
  username: string = '';
  password: string = '';
  errorMessage: boolean = false;
  userData: any = null;

  constructor(private authService: AuthService, private router: Router, private translateService: TranslateService) {
    this.translateService.setDefaultLang('en');
  }

  ngOnInit() {
    this.selectedLang = Array.from(this.langsDict.keys())[0]; 
    this.translateService.use(this.langsDict.get(this.selectedLang)!);
  }

  onLogin() {
    if (!this.username || !this.password) {
      this.errorMessage = true;
      return;
    }

    this.authService.authenticate(this.username, this.password).subscribe(
      (response) => {
        console.log('User authenticated', response);
        const token = response.token as string;  
        this.authService.saveToken(token);
        this.authService.getUserData()
        .then((data) => {
          this.userData = data;
          this.router.navigate(['/' + this.userData.role.toLowerCase() + '/training-overview']);
        })
        .catch((err) => {
          console.error('Error fetching user data:', err);
        });
      },
      (error) => {
        console.error('Authentication failed', error);
        this.errorMessage = true;
      }
    );    
  }

  changeLanguage(lang: string) {
    this.translateService.use(this.langsDict.get(lang)!);
  }
}
