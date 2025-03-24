import { Component, OnInit } from '@angular/core';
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
export class ActivetrainingoverviewComponent implements OnInit {
  training$: Observable<Training[]> | undefined;
  visibleUser: string = "";

  constructor(private service: TrainingService) {}

  ngOnInit(): void {
    this.fetchTrainingData(); // ✅ Fetch on component load

    // ✅ Listen for language changes
    window.addEventListener('languageChanged', () => {
      console.log("Language changed, fetching training data again...");
      this.fetchTrainingData();
    });
  }

  fetchTrainingData() {
    this.training$ = this.service.getActiveTrainingForUser();

    this.training$.subscribe(
      (trainings) => {
        console.log('Training data:', trainings);
      },
      (error) => {
        console.error('Error fetching training data:', error);
      }
    );
  }
}
