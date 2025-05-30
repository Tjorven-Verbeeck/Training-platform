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
import { NotfoundComponent } from './notfound/notfound.component';
import { SharedDashboardComponent } from './dashboards/shareddashboard/shareddashboard.component';
import { ModuleContentComponent } from './module/modulecontent/modulecontent.component';
import { ActivetrainingdetailComponent } from './training/activetrainingdetail/activetrainingdetail.component';
import { ProgresstrainingComponent } from './training/progresstraining/progresstraining.component';
import { SkipperassignmentComponent } from './skipper/skipperassignment/skipperassignment.component';
import { SkipperComponent } from './skipper/skipper-overview.component';
import { ExampreviewComponent } from './exam/exampreview/exampreview.component';
import { UploadComponent } from './certificate/upload/upload.component';
import { MycertificatesComponent } from './certificate/mycertificates/mycertificates.component';
import { ExamFeedbackComponent } from './exam/examfeedback/examfeedback.component';
import { SkipperResultsComponent } from './skipper/skipper-result/skipper-result.component';
import { SkipperassignmentbulkComponent } from './skipper/skipperassignmentbulk/skipperassignmentbulk.component';
import { ExamRequestFormComponent } from './exam/examrequestform/examrequestform.component';
import { ExamGuard } from './exam/exam-guard';
import { SkipperprogressComponent } from './skipper/skipperprogress/skipperprogress.component';
import { SkipperMultiExamRequestFormComponent } from './exam/skippermultiexamrequestform/skippermultiexamrequestform.component';
import { FleetExamRequestFormComponent } from './exam/fleetexamrequestform/fleetexamrequestform.component';

import { TicketcreationComponent } from './ticket/ticketcreation/ticketcreation.component';
import { PersonalticketoverviewComponent } from './ticket/personalticketoverview/personalticketoverview.component';
import { FaqComponent } from './faq/faq.component';
import { TicketoverviewComponent } from './ticket/ticketoverview/ticketoverview.component';

export const routes: Routes = [
    {path: 'administrator', component: SharedDashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator"] }, children: [
        {path:"training-overview", component: AlltrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"edit-training/:id", component: TrainingEditComponent},
        {path:"edit-module/:id", component: ModuleEditComponent},
        {path:"module-creation/:id", component: ModulecreationComponent},
        {path:"edit-component/:id", component: ComponentEditComponent},
        {path:"component-creation/:trainingId/:moduleId", component: ComponentcreationComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"skipper-overview", component: SkipperComponent},
        {path:"assign/:userId", component: SkipperassignmentComponent},
        {path:"bulk-assign/:trainingId", component: SkipperassignmentbulkComponent},
        {path:"template", component: UploadComponent},
        {path:"results/:userId", component: SkipperResultsComponent},
        {path:"progress", component: SkipperprogressComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'support', component: SharedDashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support"] }, children: [
        {path:"training-overview", component: AlltrainingoverviewComponent},
        {path:"training-creation", component: TrainingcreationComponent},
        {path:"module-creation", component: ModulecreationComponent},
        {path:"component-creation", component: ComponentcreationComponent},
        {path:"training-detail/:id", component: TrainingdetailComponent},
        {path:"edit-training/:id", component: TrainingEditComponent},
        {path:"edit-module/:id", component: ModuleEditComponent},
        {path:"module-creation/:id", component: ModulecreationComponent},
        {path:"edit-component/:id", component: ComponentEditComponent},
        {path:"component-creation/:trainingId/:moduleId", component: ComponentcreationComponent},
        {path:"module-detail/:id", component: ModuledetailComponent},
        {path:"skipper-overview", component: SkipperComponent},
        {path:"assign/:userId", component: SkipperassignmentComponent},
        {path:"bulk-assign/:trainingId", component: SkipperassignmentbulkComponent},
        {path:"results/:userId", component: SkipperResultsComponent},
        {path:"progress", component: SkipperprogressComponent},
        {path:"faq", component: FaqComponent},
        {path:"help", component: TicketoverviewComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'fleetmanager', component: SharedDashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support", "Fleetmanager"] }, children: [
        {path:"training-overview", component: ActivetrainingoverviewComponent},
        {path:"training-detail/:id", component: ActivetrainingdetailComponent},
        {path:"training/:id/modules/:moduleId", component: ModuleContentComponent },
        {path:"skipper-overview", component: SkipperComponent},
        {path:"assign/:userId", component: SkipperassignmentComponent},
        {path:"bulk-assign/:trainingId", component: SkipperassignmentbulkComponent},
        {path:"results/:userId", component: SkipperResultsComponent},
        {path:"skipper-multi-exam-request-form", component: SkipperMultiExamRequestFormComponent },
        {path:'fleet-exam-request-form', component: FleetExamRequestFormComponent },
        {path:"progress", component: SkipperprogressComponent},
        {path:"help", component: PersonalticketoverviewComponent},
        {path:"help/new", component: TicketcreationComponent},
        {path:"faq", component: FaqComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path: 'skipper', component: SharedDashboardComponent, canActivate:[AuthGuard], data: { expectedRoles: ["Administrator", "Support", "Fleetmanager", "Skipper"] }, children: [
        {path:"training-overview", component: ActivetrainingoverviewComponent},
        {path:"training-detail/:id", component: ActivetrainingdetailComponent},
        {path:"training/:id/modules/:moduleId", component: ModuleContentComponent },
        {path:"progress", component: ProgresstrainingComponent },
        {path:"exampreview", component: ExampreviewComponent, canDeactivate: [ExamGuard]},
        {path:"mycertificates", component: MycertificatesComponent },
        {path:"examfeedback", component: ExamFeedbackComponent},
        {path:"examrequestform", component: ExamRequestFormComponent },
        {path:"help", component: PersonalticketoverviewComponent},
        {path:"help/new", component: TicketcreationComponent},
        {path:"faq", component: FaqComponent},
        {path:"", redirectTo: 'training-overview', pathMatch: "full"}
    ]},
    {path:"not-found", component: NotfoundComponent},
    {path:"", redirectTo: 'login', pathMatch: "full" },
    {path:"login", component: LoginComponent},
    {path:"**", redirectTo: 'not-found', pathMatch: "full" }
];
