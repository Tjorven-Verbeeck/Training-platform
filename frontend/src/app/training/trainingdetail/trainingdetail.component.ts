import { Component, Input, input, OnInit } from '@angular/core';
import { Training } from '../../types';
import { TrainingService } from '../training.service';

@Component({
  selector: 'app-trainingdetail',
  standalone: true,
  imports: [],
  templateUrl: './trainingdetail.component.html',
  styleUrl: './trainingdetail.component.css'
})
export class TrainingdetailComponent implements OnInit{
  @Input("id") id: number = 0;
  training?: Training

  constructor(private service: TrainingService){}

  ngOnInit(): void {
    this.service.getTraining(this.id).subscribe(p=>{
      this.training = p;
    })
  }
  

}
