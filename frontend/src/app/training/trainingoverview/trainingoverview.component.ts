import { Component, numberAttribute, OnInit } from '@angular/core';
import { TrainingService } from '../training.service';
import { ConfirmResult, Training } from '../../types';
import { ConfirmdialogComponent } from "../../confirmdialog/confirmdialog.component";
import { Router } from '@angular/router';

import { RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-trainingoverview',
  standalone: true,
  imports: [ConfirmdialogComponent, RouterLink, RouterLinkActive, SharedModule, CommonModule],
  templateUrl: './trainingoverview.component.html',
  styleUrl: './trainingoverview.component.css'
})
export class TrainingoverviewComponent implements OnInit {
  training: Training[]|undefined
  isConfirmOpen = false;
  selectedItemId? :number;
  selectedItemName? :string;

  constructor(private service: TrainingService, private router: Router){
    
  }

  ngOnInit(): void {
    //change
      this.service.getAllTraining("en").subscribe( p =>{
        this.training = p;
      });
  }

  deleteTraining(id: number|undefined, name: string){
    this.selectedItemName = name;
    this.selectedItemId = id;
    this.isConfirmOpen = true;

  }

  handleConfirmation(result: ConfirmResult) {
    if (result.confirmed) {
    this.service.deleteTraining(result.id).subscribe(()=>{
      location.reload()
    },(error)=>{
      console.log(error);
    }); 
    } else {
      console.log('Deletion canceled.');
    }
    this.isConfirmOpen = false;
    this.selectedItemId = undefined;
  }

  navigateToEdit(id: number | undefined) {
    this.router.navigate(['/admin/edit-training', id]);
  }

}
