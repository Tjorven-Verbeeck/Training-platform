import { Routes } from '@angular/router';
import { AdmindashboardComponent } from './dashboards/admindashboard/admindashboard.component';
import { TrainingcreationComponent } from './training/trainingcreation/trainingcreation.component';
import { ModulecreationComponent } from './module/modulecreation/modulecreation.component';
import { ComponentcreationComponent } from './component/componentcreation/componentcreation.component';
import { TrainingEditComponent } from './training/training-edit/training-edit.component';
import { TrainingdetailComponent } from './training/trainingdetail/trainingdetail.component';
import { ModuledetailComponent } from './module/moduledetail/moduledetail.component';
import { ModuleEditComponent } from './module/module-edit/module-edit.component';
import { ComponentEditComponent } from './component/component-edit/component-edit.component';
import { AuthGuard } from './auth/auth.guard';
import { SkipperdashboardComponent } from './dashboards/skipperdashboard/skipperdashboard.component';
import { FleetmanagerdashboardComponent } from './dashboards/fleetmanagerdashboard/fleetmanagerdashboard.component';
import { HelpdeskdashboardComponent } from './dashboards/helpdeskdashboard/helpdeskdashboard.component';
import { SharedtrainingoverviewComponent } from './training/sharedtrainingoverview/sharedtrainingoverview.component';
import { ActivetrainingoverviewComponent } from './training/activetrainingoverview/activetrainingoverview.component';
import { AlltrainingoverviewComponent } from './training/alltrainingoverview/alltrainingoverview.component';
import { LoginComponent } from './auth/login/login.component';

//TO DO bij merge na mij: pas/verwijder dit eventueel indien je het al implementeert
import { TrainingModulesComponent } from './training/trainingmodules/trainingmodules.component';
import { NotfoundComponent } from './notfound/notfound.component';

export const routes: Routes = [
    {path: 'administrator', component: AdmindashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator"] }, children: [
        {path:"training-overview", component: AlltrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"edit-training/:id", component: TrainingEditComponent},
        {path:"edit-module/:id", component: ModuleEditComponent},
        {path:"edit-component/:id", component: ComponentEditComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"training/:id/modules", component: TrainingModulesComponent },
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'support', component: HelpdeskdashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support"] }, children: [
        {path:"training-overview", component: AlltrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"edit-training/:id", component: TrainingEditComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"training/:id/modules", component: TrainingModulesComponent },
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'fleetmanager', component: FleetmanagerdashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support", "Fleetmanager"] }, children: [
        {path:"training-overview", component: ActivetrainingoverviewComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"training/:id/modules", component: TrainingModulesComponent },
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'skipper', component: SkipperdashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support", "Fleetmanager", "Skipper"] }, children: [
        {path:"training-overview", component: ActivetrainingoverviewComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"training/:id/modules", component: TrainingModulesComponent },
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: "", redirectTo: 'login', pathMatch: "full" },
    {path:"login", component: LoginComponent},
    {path:"**", component: NotfoundComponent}
];
