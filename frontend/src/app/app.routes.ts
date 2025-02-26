import { Routes } from '@angular/router';
import { TrainingoverviewComponent } from './training/trainingoverview/trainingoverview.component';
import { VideoUploadComponent } from './video/video-upload/video-upload.component';

export const routes: Routes = [
    {path:"trainingoverview", component: TrainingoverviewComponent},
    { path: "upload-video", component: VideoUploadComponent }, 
    {path:"", redirectTo:"trainingoverview", pathMatch: "full"}
];
