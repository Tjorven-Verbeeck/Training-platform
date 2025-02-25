import { Component } from '@angular/core';
import { TrainingService } from '../training.service';

@Component({
  selector: 'app-trainingbanner',
  standalone: true,
  imports: [],
  templateUrl: './trainingbanner.component.html',
  styleUrl: './trainingbanner.component.css'
})
export class TrainingbannerComponent {

  file : byte[]|undefined;

  constructor(private service: TrainingService) {}

  saveImage(){
    this.service.saveImage(this.file)
  }
}
