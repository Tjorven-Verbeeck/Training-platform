import { Component, Input } from '@angular/core';
import { ConfirmResult, Training } from '../../types';
import { TrainingService } from '../training.service';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { ConfirmdialogComponent } from '../../confirmdialog/confirmdialog.component';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth/auth.service';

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
  userData: any = [];

    isConfirmOpen = false;
    selectedItemId? :number;
    selectedItemName? :string;
  
    constructor(private service: TrainingService, private router: Router, private authService: AuthService){
    }
  
    async ngOnInit() {
      try {
        this.userData = await this.authService.getUserData();
      } catch (error) {
        console.error('Error fetching user data:', error);
        this.userData = null;
      }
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
      this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/edit-training', id]);
    }
}
