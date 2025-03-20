import { Component } from '@angular/core';
import { TrainingcreationComponent } from "./training/trainingcreation/trainingcreation.component";
import { RouterOutlet } from '@angular/router';
import { TestComponent } from "./test/test.component";
import { routes } from './app.routes';
import { AdmindashboardComponent } from './admindashboard/admindashboard.component';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { AuthInterceptor } from './auth/auth.interceptor';


@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'frontend';
}
