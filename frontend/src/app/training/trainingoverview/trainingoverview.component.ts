import { Component, OnInit } from '@angular/core';
import { TrainingService } from '../training.service';
import { training } from '../../types';

@Component({
  selector: 'app-trainingoverview',
  standalone: true,
  imports: [],
  templateUrl: './trainingoverview.component.html',
  styleUrl: './trainingoverview.component.css'
})
export class TrainingoverviewComponent implements OnInit {
  training: training[]|undefined

  constructor(private service: TrainingService){
    
  }
  ngOnInit(): void {
      this.service.getAllTraining().subscribe( p =>{
        this.training = p;
      });
  }

}
