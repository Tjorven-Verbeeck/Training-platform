import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { Training } from '../../types';
import { SharedtrainingoverviewComponent } from "../sharedtrainingoverview/sharedtrainingoverview.component";
import { Observable } from 'rxjs';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-activetrainingoverview',
  standalone: true,
  imports: [SharedtrainingoverviewComponent, SharedModule],
  templateUrl: './activetrainingoverview.component.html',
  styleUrl: './activetrainingoverview.component.css'
})
export class ActivetrainingoverviewComponent {
  training$: Observable<Training[]> | undefined;
  visibleUser: String = "";

  constructor(private service: TrainingService) {}

ngOnInit(): void {
  this.training$ = this.service.getActiveTrainingForUser();
}
}
