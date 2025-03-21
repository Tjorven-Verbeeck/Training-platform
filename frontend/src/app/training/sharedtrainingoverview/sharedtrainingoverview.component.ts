import { Component, Input } from '@angular/core';
import { ConfirmResult, Training } from '../../types';
import { TrainingService } from '../training.service';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { ConfirmdialogComponent } from '../../confirmdialog/confirmdialog.component';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-sharedtrainingoverview',
  standalone: true,
  imports: [ConfirmdialogComponent, RouterLink, RouterLinkActive, SharedModule, CommonModule],
  templateUrl: './sharedtrainingoverview.component.html',
  styleUrl: './sharedtrainingoverview.component.css'
})
export class SharedtrainingoverviewComponent {
  @Input() training: Training[] | null = null;
  @Input() visibleUser: string = '';

    isConfirmOpen = false;
    selectedItemId? :number;
    selectedItemName? :string;
  
    constructor(private service: TrainingService, private router: Router){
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
      this.router.navigate(['/administrator/edit-training', id]);
    }
}
