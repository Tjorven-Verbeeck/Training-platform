import { Component, Input, input, OnInit } from '@angular/core';
import { Training } from '../../types';
import { TrainingService } from '../training.service';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { ModulelistComponent } from "../../module/modulelist/modulelist.component";
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-trainingdetail',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, ModulelistComponent, CommonModule],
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
