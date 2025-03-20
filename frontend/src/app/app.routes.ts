import { Routes } from '@angular/router';
import { AdmindashboardComponent } from './dashboards/admindashboard/admindashboard.component';
import { TrainingcreationComponent } from './training/trainingcreation/trainingcreation.component';
import { ModulecreationComponent } from './module/modulecreation/modulecreation.component';
import { ComponentcreationComponent } from './component/componentcreation/componentcreation.component';
import { TrainingEditComponent } from './training/training-edit/training-edit.component';
import { TrainingdetailComponent } from './training/trainingdetail/trainingdetail.component';
import { ModuledetailComponent } from './module/moduledetail/moduledetail.component';
import { AuthGuard } from './auth/auth.guard';
import { SkipperdashboardComponent } from './dashboards/skipperdashboard/skipperdashboard.component';
import { FleetmanagerdashboardComponent } from './dashboards/fleetmanagerdashboard/fleetmanagerdashboard.component';
import { HelpdeskdashboardComponent } from './dashboards/helpdeskdashboard/helpdeskdashboard.component';
import { SharedtrainingoverviewComponent } from './training/sharedtrainingoverview/sharedtrainingoverview.component';
import { ActivetrainingoverviewComponent } from './training/activetrainingoverview/activetrainingoverview.component';
import { AlltrainingoverviewComponent } from './training/alltrainingoverview/alltrainingoverview.component';
import { LoginComponent } from './auth/login/login.component';

export const routes: Routes = [
    {path: 'admin', component: AdmindashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["admin"] }, children: [
        {path:"training-overview", component: AlltrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"edit-training/:id", component: TrainingEditComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'helpdesk', component: HelpdeskdashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["admin", "helpdesk"] }, children: [
        {path:"training-overview", component: AlltrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"edit-training/:id", component: TrainingEditComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'fleetmanager', component: FleetmanagerdashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["admin", "helpdesk", "fleetmanager"] }, children: [
        {path:"training-overview", component: ActivetrainingoverviewComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'skipper', component: SkipperdashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["admin", "helpdesk", "fleetmanager", "skipper"] }, children: [
        {path:"training-overview", component: ActivetrainingoverviewComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path:"login", component: LoginComponent    }
];
