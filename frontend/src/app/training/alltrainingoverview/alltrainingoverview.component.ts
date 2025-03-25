import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { Training } from '../../types';
import { Observable } from 'rxjs';
import { SharedtrainingoverviewComponent } from '../sharedtrainingoverview/sharedtrainingoverview.component';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-alltrainingoverview',
  standalone: true,
  imports: [SharedtrainingoverviewComponent, SharedModule],
  templateUrl: './alltrainingoverview.component.html',
  styleUrl: './alltrainingoverview.component.css'
})
export class AlltrainingoverviewComponent {
  training$: Observable<Training[]> | undefined;
  visibleUser: String = "";

  constructor(private service: TrainingService) {}

  ngOnInit(): void {
    this.training$ = this.service.getAllTraining("en");
  }
}
