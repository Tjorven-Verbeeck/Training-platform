import { Component } from '@angular/core';
import { SharedDashboardComponent } from "../shareddashboard/shareddashboard.component";

@Component({
  selector: 'app-fleetmanagerdashboard',
  standalone: true,
  imports: [SharedDashboardComponent],
  templateUrl: './fleetmanagerdashboard.component.html',
  styleUrl: './fleetmanagerdashboard.component.css'
})
export class FleetmanagerdashboardComponent {

}
