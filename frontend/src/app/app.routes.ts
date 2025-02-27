import { Routes } from '@angular/router';
import { TrainingoverviewComponent } from './training/trainingoverview/trainingoverview.component';
import { AdmindashboardComponent } from './admindashboard/admindashboard.component';
import { TrainingcreationComponent } from './training/trainingcreation/trainingcreation.component';
import { TrainingdetailComponent } from './training/trainingdetail/trainingdetail.component';

export const routes: Routes = [
    {path: 'admin', component: AdmindashboardComponent, children: [
        {path:"training-overview", component: TrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
];
