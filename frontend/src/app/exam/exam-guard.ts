import { Injectable } from '@angular/core';
import { CanDeactivate } from '@angular/router';
import { ExampreviewComponent } from './exampreview/exampreview.component';
import { Observable } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class ExamGuard implements CanDeactivate<ExampreviewComponent> {
    canDeactivate(
        component: ExampreviewComponent
    ): boolean | Observable<boolean> | Promise<boolean> {
        if (!component.exam || component.submission || component.examresult) {
            return true;
        }

        const confirmation = window.confirm(
            'Are you sure you want to leave? Your exam will be submitted as is.'
        );

        if (confirmation) {
            component.submitExam();
        }

        return confirmation;
    }
}