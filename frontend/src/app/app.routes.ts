import { Routes } from '@angular/router';
import { TrainingoverviewComponent } from './training/trainingoverview/trainingoverview.component';
import { VideoUploadComponent } from './video/video-upload/video-upload.component';
import { AdmindashboardComponent } from './admindashboard/admindashboard.component';
import { TrainingcreationComponent } from './training/trainingcreation/trainingcreation.component';
import { ModulecreationComponent } from './module/modulecreation/modulecreation.component';
import { ComponentcreationComponent } from './component/componentcreation/componentcreation.component';
import { TrainingEditComponent } from './training/training-edit/training-edit.component';
import { TrainingdetailComponent } from './training/trainingdetail/trainingdetail.component';
import { ModuledetailComponent } from './module/moduledetail/moduledetail.component';
import { ModuleEditComponent } from './module/module-edit/module-edit.component';
import { ComponentEditComponent } from './component/component-edit/component-edit.component';

export const routes: Routes = [
    {path: 'admin', component: AdmindashboardComponent, children: [
        {path:"training-overview", component: TrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"upload-video", component: VideoUploadComponent},
        {path:"edit-training/:id", component: TrainingEditComponent},
        {path:"edit-module/:id", component: ModuleEditComponent},
        {path:"edit-component/:id", component: ComponentEditComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
];
