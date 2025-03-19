import { Component } from '@angular/core';
import { SharedDashboardComponent } from "../shareddashboard/shareddashboard.component";

@Component({
  selector: 'app-skipperdashboard',
  standalone: true,
  imports: [SharedDashboardComponent],
  templateUrl: './skipperdashboard.component.html',
  styleUrl: './skipperdashboard.component.css'
})
export class SkipperdashboardComponent {

}
