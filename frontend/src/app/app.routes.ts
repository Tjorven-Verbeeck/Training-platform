import { Routes } from '@angular/router';
import { TrainingcreationComponent } from './training/trainingcreation/trainingcreation.component';
import { ModulecreationComponent } from './module/modulecreation/modulecreation.component';
import { ComponentcreationComponent } from './component/componentcreation/componentcreation.component';
import { TrainingEditComponent } from './training/training-edit/training-edit.component';
import { TrainingdetailComponent } from './training/trainingdetail/trainingdetail.component';
import { ModuledetailComponent } from './module/moduledetail/moduledetail.component';
import { ModuleEditComponent } from './module/module-edit/module-edit.component';
import { ComponentEditComponent } from './component/component-edit/component-edit.component';
import { AuthGuard } from './auth/auth.guard';
import { ActivetrainingoverviewComponent } from './training/activetrainingoverview/activetrainingoverview.component';
import { AlltrainingoverviewComponent } from './training/alltrainingoverview/alltrainingoverview.component';
import { LoginComponent } from './auth/login/login.component';

//TO DO bij merge na mij: pas/verwijder dit eventueel indien je het al implementeert
import { TrainingModulesComponent } from './training/trainingmodules/trainingmodules.component';
import { NotfoundComponent } from './notfound/notfound.component';
import { SharedDashboardComponent } from './dashboards/shareddashboard/shareddashboard.component';
import { ModuleContentComponent } from './module/modulecontent/modulecontent.component';

export const routes: Routes = [
    {path: 'administrator', component: SharedDashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator"] }, children: [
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
        {path:"", redirectTo: 'training-overview', pathMatch: "full"},
        {path:"**", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'support', component: SharedDashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support"] }, children: [
        {path:"training-overview", component: AlltrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"edit-training/:id", component: TrainingEditComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"training/:id/modules", component: TrainingModulesComponent },
        {path:"", redirectTo: 'training-overview', pathMatch: "full"},
        {path:"**", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'fleetmanager', component: SharedDashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support", "Fleetmanager"] }, children: [
        {path:"training-overview", component: ActivetrainingoverviewComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"training/:id/modules", component: TrainingModulesComponent },
        {path:"training/:id/modules/:moduleId", component: ModuleContentComponent },
        {path:"", redirectTo: 'training-overview', pathMatch: "full"},
        {path:"**", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'skipper', component: SharedDashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support", "Fleetmanager", "Skipper"] }, children: [
        {path:"training-overview", component: ActivetrainingoverviewComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"training/:id/modules", component: TrainingModulesComponent },
        {path:"training/:id/modules/:moduleId", component: ModuleContentComponent },
        {path:"", redirectTo: 'training-overview', pathMatch: "full"},
        {path:"**", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: "not-found", component: NotfoundComponent},
    {path: "", redirectTo: 'login', pathMatch: "full" },
    {path:"login", component: LoginComponent},
    {path:"**", redirectTo: 'not-found', pathMatch: "full" }
];
