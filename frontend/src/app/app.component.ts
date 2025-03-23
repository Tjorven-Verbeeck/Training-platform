import { Component } from '@angular/core';
import { NavigationStart, Router, RouterOutlet } from '@angular/router';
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
