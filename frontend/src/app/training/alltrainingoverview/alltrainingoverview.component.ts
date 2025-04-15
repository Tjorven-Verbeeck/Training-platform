import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { ConfirmResult, Training } from '../../types';
import { Observable } from 'rxjs';
import { SharedtrainingoverviewComponent } from '../sharedtrainingoverview/sharedtrainingoverview.component';
import { SharedModule } from '../../../shared/shared.module';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { ConfirmdialogComponent } from '../../confirmdialog/confirmdialog.component';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-alltrainingoverview',
  standalone: true,
  imports: [ConfirmdialogComponent, RouterLink, RouterLinkActive, SharedModule, CommonModule],
  templateUrl: './alltrainingoverview.component.html',
  styleUrl: './alltrainingoverview.component.css'
})
export class AlltrainingoverviewComponent {
  training: Training[] | undefined;
  visibleUser: String = "";  
  userData: any = [];
  isConfirmOpen = false;
  selectedItemId? :number;
  selectedItemName? :string;
  products: any = ["All"] ;
  showTraining: Training[]| undefined;
  selectedProduct: string = "All";
    
      constructor(private service: TrainingService, private router: Router, private authService: AuthService){
      }
    
      async ngOnInit() {
        this.service.getAllTraining().subscribe(p =>{
          this.training = p
          this.showTraining = p
        })
        try {
          this.userData = await this.authService.getUserData();
          this.products = this.products.concat(this.userData.products);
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
      applyFilter(product: string) {
        if(product == "All" ){
          this.showTraining = this.training
        }else{
          this.showTraining = this.training?.filter(p => p.product == product)
        }
          
         
      }
}
