import { Routes } from '@angular/router';
import { TrainingoverviewComponent } from './training/trainingoverview/trainingoverview.component';
import { VideoUploadComponent } from './video/video-upload/video-upload.component';
import { AdmindashboardComponent } from './admindashboard/admindashboard.component';
import { TrainingcreationComponent } from './training/trainingcreation/trainingcreation.component';
import { ModulecreationComponent } from './module/modulecreation/modulecreation.component';
import { ComponentcreationComponent } from './component/componentcreation/componentcreation.component';

export const routes: Routes = [
    {path: 'admin', component: AdmindashboardComponent, children: [
        {path:"training-overview", component: TrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"upload-video", component: VideoUploadComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
];
