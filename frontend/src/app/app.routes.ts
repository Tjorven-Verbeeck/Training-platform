import { Routes } from '@angular/router';
import { TrainingoverviewComponent } from './training/trainingoverview/trainingoverview.component';

export const routes: Routes = [
    {path:"trainingoverview", component: TrainingoverviewComponent},
    {path:"", redirectTo:"trainingoverview", pathMatch: "full"}
];
