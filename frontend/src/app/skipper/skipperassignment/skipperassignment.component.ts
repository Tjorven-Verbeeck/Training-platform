import { Component, OnInit } from '@angular/core';
import {   Assignment, SkipperDTO, Training } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { ActivatedRoute, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth/auth.service';
import { TrainingService } from '../../training/training.service';
import { SkipperService } from '../skipper.service';
@Component({
  selector: 'app-skipperassignment',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, SharedModule, CommonModule],
  templateUrl: './skipperassignment.component.html',
  styleUrl: './skipperassignment.component.css'
})
export class SkipperassignmentComponent implements OnInit {
 training: Training[] | undefined;
    visibleUser: string = "";
    userData: any = [];
    isConfirmOpen = false;
    selectedItemId? :number;
    selectedItemName? :string;
    products: any = ["All"] ;
    showTraining: Training[]| undefined;
    searchText: string = '';
    selectedTrainings: any[] = [];
    userId: string = "";
    assigned: Assignment[] |undefined; 
    skipperName: string ="";
    skippers: SkipperDTO[] = [];
      
        constructor(private service: TrainingService, private authService: AuthService,private skipperService: SkipperService,private route: ActivatedRoute,private router: Router ){
        }
      
        async ngOnInit() {
          try {
            this.userId = this.route.snapshot.paramMap.get('userId') || '';
            this.fetchSkippers();
            this.skipperService.getAllAssignmentForUser(this.userId).subscribe(p=>{
              this.assigned = p
            })
            this.userData = await this.authService.getUserData();
            this.products = this.products.concat(this.userData.products);


          } catch (error) {
            console.error('Error fetching user data:', error);
            this.userData = null;
          }
          
          this.service.getActiveTrainingForUser().subscribe(
            p=>{
              this.training = p
              this.applyFilter();
            }
            
          )  
        }
    
        fetchSkippers(): void {
          this.skipperService.getAllSkipper().subscribe(p => {
            this.skippers = p;
        
            this.skippers.forEach(sk => {
              if (sk.userId === this.userId) {
                this.skipperName = sk.firstname + " " + sk.lastname;
              }
            });
          });
        }
        
        

        applyCombinedFilter() {
          const keyword = this.searchText?.toLowerCase() || '';
        
          this.showTraining = this.training?.filter(item => {
            

            const matchesSearch =
              item.name?.toLowerCase().includes(keyword) 
        
            return matchesSearch;
          }) || [];
        }
        onSearchChange() {
          this.applyCombinedFilter();
        }
        
        applyFilter() {
          this.applyCombinedFilter();
        }
        
        
        

  toggleTrainingSelection(training: any) {
    const index = this.selectedTrainings.findIndex(t => t.id === training.id);
    if (index === -1) {
      this.selectedTrainings.push(training);
    } else {
      this.selectedTrainings.splice(index, 1);
    }
  }

  isSelected(training: any): boolean {
    return this.selectedTrainings.some(t => t.id === training.id);
  }

  assignSelectedTraining(){
    const trainingIds = this.selectedTrainings.map(t => t.id);
    this.skipperService.assignTrainings(this.userId, trainingIds).subscribe();
    console.log("assigned")
    this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/skipper-overview']);

  }
  isAssigned(training: Training): boolean {
    return this.assigned?.some(a => a.trainingId === training.id) ?? false;
  }
  
}
