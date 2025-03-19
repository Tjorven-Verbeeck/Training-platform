import { Component, NgModule } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';


@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule,FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  username: string = '';
  password: string = '';
  errorMessage: string = '';
  userData: any = null;

  constructor(private authService: AuthService, private router: Router) {}

  onLogin() {
    if (!this.username || !this.password) {
      this.errorMessage = 'Please enter both username and password';
      return;
    }

    this.authService.authenticate(this.username, this.password).subscribe(
      (response) => {
        console.log('User authenticated', response);
        const token = response.token as string;  
        this.authService.saveToken(token);
        this.router.navigate(['/admin/training-overview']);
      },
      (error) => {
        console.error('Authentication failed', error);
        this.errorMessage = 'Invalid credentials, please try again';
      }
    );
  }
}
