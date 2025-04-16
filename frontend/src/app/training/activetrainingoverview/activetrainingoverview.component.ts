  import { Component, OnInit } from '@angular/core';
  import { TrainingService } from '../training.service';
  import {  Training } from '../../types';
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
    searchText: string = '';
      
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
              this.applyFilter(this.selectedProduct);
            }
            
          )  
        }
    
        navigateToEdit(id: number | undefined) {
          this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/edit-training', id]);
        }

        applyCombinedFilter() {
          const keyword = this.searchText?.toLowerCase() || '';
        
          this.showTraining = this.training?.filter(item => {
            const matchesProduct =
              this.selectedProduct === 'All' || item.product === this.selectedProduct;
        
            const matchesSearch =
              item.name?.toLowerCase().includes(keyword) 
        
            return matchesProduct && matchesSearch;
          }) || [];
        }
        onSearchChange() {
          this.applyCombinedFilter();
        }
        
        applyFilter(product: string) {
          this.selectedProduct = product;
          this.applyCombinedFilter();
        }
        
          }
