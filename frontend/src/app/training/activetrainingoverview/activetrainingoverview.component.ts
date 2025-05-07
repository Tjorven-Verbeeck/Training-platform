
import { Component, OnInit } from '@angular/core';
import { TrainingService } from '../training.service';
import {  AssignedTraining, Assignment, Training } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth/auth.service';
import { TranslateService } from '@ngx-translate/core';
import { SkipperService } from '../../skipper/skipper.service';

  @Component({
    selector: 'app-activetrainingoverview',
    standalone: true,
    imports: [ RouterLink, RouterLinkActive, SharedModule, CommonModule],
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
    assigned?: Assignment[];
    assignedTrainings?: AssignedTraining[];
      
    constructor(
      private service: TrainingService, 
      private router: Router, 
      private authService: AuthService, 
      private translate: TranslateService, 
      private skipperService: SkipperService
    ){}

    async ngOnInit() {
      try {
        this.userData = await this.authService.getUserData();
        this.products = this.products.concat(this.userData.products);
        if (this.userData.role === "Fleetmanager") {
          this.skipperService.getFleetProducts().subscribe(products => {
            this.products = ['All', ...products];
          }, error => {
              console.error('Failed to fetch fleet products:', error);
            });
          }
          this.skipperService.getAllAssignmentForUser(this.userData.userId).subscribe(
            p =>{
              this.assigned = p
            }
          )
          
          
        } catch (error) {
          console.error('Error fetching user data:', error);
          this.userData = null;
        }
      this.service.getActiveTrainingForUser().subscribe(
        p=>{
          this.training = p
          this.assignedTrainings = this.training;
          this.assignedTrainings = this.training?.filter(training =>
            this.assigned?.some(assigned => {
              return training.id === assigned.trainingId;
            })
          ).map(training => {
            const matchingAssignment = this.assigned?.find(a => a.trainingId === training.id);
            return {
              ...training,
              assignmentDate: matchingAssignment?.date 
            };
          });
          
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
        const matchesProduct = this.selectedProduct === 'All' || item.product === this.selectedProduct;
        
        const matchesSearch = item.name?.toLowerCase().includes(keyword) 
        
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

    getTimeAgo(dateString: string): string {
      if (!dateString) return "";
        
      const time = new Date(dateString).getTime();
      const now = Date.now();
      const diffMs = now - time;
        
      const seconds = Math.floor(diffMs / 1000);
      const minutes = Math.floor(seconds / 60);
      const hours = Math.floor(minutes / 60);
      const days = Math.floor(hours / 24);
        
      let timeAgoText = '';
        
      if (days > 0) {
        const key = days === 1 ? 'TIME_AGO.DAY' : 'TIME_AGO.DAYS';
        timeAgoText = this.translate.instant(key, { count: days });
      } else if (hours > 0) {
        const key = hours === 1 ? 'TIME_AGO.HOUR' : 'TIME_AGO.HOURS';
        timeAgoText = this.translate.instant(key, { count: hours });
      } else if (minutes > 0) {
        const key = minutes === 1 ? 'TIME_AGO.MINUTE' : 'TIME_AGO.MINUTES';
        timeAgoText = this.translate.instant(key, { count: minutes });
      } else {
        timeAgoText = this.translate.instant('TIME_AGO.JUST_NOW');
      }

      const lastAccessed = this.translate.instant('LAST_ACCESSED'); 
      return `${lastAccessed} ${timeAgoText}`;
    }
}
