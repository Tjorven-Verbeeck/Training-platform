import { Component, Input, OnInit } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { ModulelistComponent } from '../../sharedui/modulelist/modulelist.component';
import { SharedModule } from '../../../shared/shared.module';
import { CommonModule } from '@angular/common';
import { TrainingService } from '../training.service';
import { AuthService } from '../../auth/auth.service';
import { Training } from '../../types';

@Component({
  selector: 'app-activetrainingdetail',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, ModulelistComponent, SharedModule, CommonModule],
  templateUrl: './activetrainingdetail.component.html',
  styleUrl: './activetrainingdetail.component.css'
})
export class ActivetrainingdetailComponent implements OnInit{
    @Input("id") id: number = 0;
    training?: Training;
    userData: any = [];
    completed: number = 0;

    constructor(private service: TrainingService, private authService: AuthService){}
      async ngOnInit(): Promise<void> {
        try{
        this.userData = await this.authService.getUserData();
        this.service.getActiveTrainingById(this.id).subscribe(p=>{
          this.training = p;
          console.log(this.training)
        })
      } catch (error) {
        console.error('Error fetching user data:', error);
        this.userData = null;
      }
      }

}
