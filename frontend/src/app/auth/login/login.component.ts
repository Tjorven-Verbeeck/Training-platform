import { Component } from '@angular/core';
import { AuthService } from '../auth.service';
import { Router } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  standalone: true,
  imports: [ SharedModule ],
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  username: string = '';
  password: string = '';
  errorMessage: boolean = false;

  langsDict: Map<string, string> = new Map([
    ['English', 'en'],
    ['French', 'fr'],
    ['Dutch', 'nl'],
    ['German', 'de']
  ]);

  selectedLang: string = '';

  userData: any = []

  constructor(
    private authService: AuthService, 
    private router: Router, 
    private translateService: TranslateService
  ) {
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

    this.authService.authenticate(this.username.trim(), this.password).subscribe(
      (response) => {
        console.log('User authenticated', response); 
        
        if (response === 'Login successful') {
          this.authService.getUserData().then((data) => {
            this.userData = data;    
            if (this.userData.role) {
              this.router.navigate(['/' + this.userData.role.toLowerCase() + '/training-overview']);
            }
          });
        } else {
          this.errorMessage = true;
        }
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
