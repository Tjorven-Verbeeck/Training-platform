import { Component } from '@angular/core';
import { AuthService } from '../auth.service';
import { ActivatedRoute, Router } from '@angular/router';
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

  selectedLang: string = 'English'; 

  userData: any = [];

  constructor(
    private authService: AuthService, 
    private router: Router, 
    private translateService: TranslateService,
    private route: ActivatedRoute
  ) {
    this.translateService.setDefaultLang('en'); 
  }

  ngOnInit() {
    
    const storedLang = localStorage.getItem('selectedLang') || 'en';
    this.selectedLang = this.getLanguageName(storedLang); 
    this.translateService.use(storedLang);

    this.route.queryParams.subscribe(params => {
      const token = params['token'];
      if(token) {
        this.authService.authenticateWithToken(token).subscribe(
          (response) => {
            if (response == "Login successful") {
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
        )
      }
    })
  }
  
  getLanguageName(langCode: string): string {
    for (let [lang, code] of this.langsDict) {
      if (code === langCode) {
        return lang;
      }
    }
    return 'English'; 
  }

  onLogin() {
    if (!this.username || !this.password) {
      this.errorMessage = true;

      console.log(this.selectedLang);
      const storedLang = localStorage.getItem('selectedLang') || 'en';
      console.log(storedLang);
      this.translateService.use(storedLang);

      return;
    }

    this.authService.authenticate(this.username.trim(), this.password).subscribe(
      (response) => {
        console.log('User authenticated', response); 
        console.log(this.selectedLang);
        const storedLang = localStorage.getItem('selectedLang') || 'en';
        console.log(storedLang);
        
        this.translateService.use(storedLang);

        if (response === 'Login successful') {
          this.authService.getUserData().then((data) => {

            const storedLang = localStorage.getItem('selectedLang') || 'en';
            this.translateService.use(storedLang);

            this.userData = data;    
            if (this.userData.role) {

              const storedLang = localStorage.getItem('selectedLang') || 'en';
              this.translateService.use(storedLang);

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
    const languageCode = this.langsDict.get(lang) || 'en';
    this.translateService.use(languageCode); 
    this.selectedLang = lang; 

    console.log("this.selectedLang: " + this.selectedLang);
    console.log("LanguageCode: " + languageCode);
    const storedLang = localStorage.getItem('selectedLang') || 'en';

    setTimeout(() => {
      const languageCode = this.langsDict.get(lang) || 'en';

      console.log("languageCode in timeout" + languageCode)
      localStorage.setItem('selectedLang', languageCode); 
    }, 10);


    //localStorage.setItem('selectedLang', languageCode); 
  }
}
