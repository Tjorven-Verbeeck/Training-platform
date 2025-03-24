import { Component } from '@angular/core';
import { SharedDashboardComponent } from "../shareddashboard/shareddashboard.component";

@Component({
  selector: 'app-helpdeskdashboard',
  standalone: true,
  imports: [SharedDashboardComponent],
  templateUrl: './helpdeskdashboard.component.html',
  styleUrl: './helpdeskdashboard.component.css'
})
export class HelpdeskdashboardComponent {

}
