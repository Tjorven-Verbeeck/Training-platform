import { Component } from '@angular/core';
import { RouterModule, RouterOutlet } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { SharedModule } from '../../../shared/shared.module';
import { SaveServiceService } from '../../save-service.service';
import { SharedDashboardComponent } from '../shareddashboard/shareddashboard.component';

@Component({
  selector: 'app-admindashboard',
  standalone: true,
  imports: [SharedDashboardComponent],
  templateUrl: './admindashboard.component.html',
  styleUrl: './admindashboard.component.css'
})
export class AdmindashboardComponent {

}
