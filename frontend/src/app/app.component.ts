import { Component } from '@angular/core';
import { TrainingcreationComponent } from "./training/trainingcreation/trainingcreation.component";
import { NavigationStart, Router, RouterOutlet } from '@angular/router';
import { TestComponent } from "./test/test.component";
import { routes } from './app.routes';
import { AdmindashboardComponent } from './admindashboard/admindashboard.component';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { AuthInterceptor } from './auth/auth.interceptor';
import { AuthService } from './auth/auth.service';


@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'frontend';
  constructor(private router: Router, private authService: AuthService) {}

  ngOnInit(): void {
    this.router.events.subscribe(event => {
      if (event instanceof NavigationStart) {
        this.checkUserAuthentication();
      }
    });
  }
  private checkUserAuthentication(): void {
    this.authService.getUserData().subscribe(
      user => {
        console.log('User authenticated:', user);
      },
      error => {
        console.log('User not authenticated, redirecting to login...');
        this.router.navigate(['/login']);
      }
    );}
}
