import { Component, OnInit } from '@angular/core';
import { TrainingService } from '../training.service';
import { ConfirmResult, Training } from '../../types';
import { SharedtrainingoverviewComponent } from "../sharedtrainingoverview/sharedtrainingoverview.component";
import { Observable } from 'rxjs';
import { SharedModule } from '../../../shared/shared.module';
import { ConfirmdialogComponent } from '../../confirmdialog/confirmdialog.component';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-activetrainingoverview',
  standalone: true,
  imports: [ConfirmdialogComponent, RouterLink, RouterLinkActive, SharedModule, CommonModule],
  templateUrl: './activetrainingoverview.component.html',
  styleUrl: './activetrainingoverview.component.css'
})
export class ActivetrainingoverviewComponent implements OnInit {
  training: Training[] | undefined;
  visibleUser: string = "";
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
        try {
          this.userData = await this.authService.getUserData();
          this.products = this.products.concat(this.userData.products);

        } catch (error) {
          console.error('Error fetching user data:', error);
          this.userData = null;
        }
        this.service.getActiveTrainingForUser().subscribe(
          p=>{
            this.training = p
            this.showTraining = p
          }
        )

    
    window.addEventListener('languageChanged', () => {
      console.log("Language changed, fetching training data again...");
      this.service.getActiveTrainingForUser().subscribe(
        p=>{
          this.training = p
        }
      )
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
