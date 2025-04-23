import { Component, OnInit } from '@angular/core';
import { ConfirmdialogComponent } from '../../confirmdialog/confirmdialog.component';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { TrainingService } from '../training.service';
import { Training } from '../../types';
import { AuthService } from '../../auth/auth.service';
import { TranslateService } from '@ngx-translate/core';


@Component({
  selector: 'app-progresstraining',
  standalone: true,
  imports: [ConfirmdialogComponent, RouterLink, RouterLinkActive, SharedModule, CommonModule],
  templateUrl: './progresstraining.component.html',
  styleUrl: './progresstraining.component.css'
})
export class ProgresstrainingComponent implements OnInit{
  training: Training[] | undefined;
      visibleUser: string = "";
      userData: any = [];
      isConfirmOpen = false;
      selectedItemId? :number;
      selectedItemName? :string;
      products: any = ["All","Complete"] ;
      showTraining: Training[]| undefined;
      selectedProduct: string = "All";
      searchText: string = '';
      timePassed: Date|undefined;
        
          constructor(private service: TrainingService, private router: Router, private authService: AuthService ,private translate: TranslateService){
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
              let matchesProduct = false;
          
              if (this.selectedProduct === 'All') {
                matchesProduct = item.progressPercentage > 0;
              } else if (this.selectedProduct === 'Complete') {
                matchesProduct = item.progressPercentage === 100;
              } else {
                matchesProduct = item.product === this.selectedProduct && item.progressPercentage > 0;
              }
          
              const matchesSearch =
                item.name?.toLowerCase().includes(keyword);
          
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
