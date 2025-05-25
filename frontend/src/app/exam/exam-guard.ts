import { ApplicationRef, ComponentRef, createComponent, Injectable } from '@angular/core';
import { CanDeactivate } from '@angular/router';
import { ExampreviewComponent } from './exampreview/exampreview.component';
import { from, Observable } from 'rxjs';
import { ExamGuardPopupComponent } from './exam-guard-popup';

@Injectable({
    providedIn: 'root'
})
export class ExamGuard implements CanDeactivate<ExampreviewComponent> {
    constructor(private appRef: ApplicationRef) { }

    canDeactivate(component: ExampreviewComponent): Observable<boolean> | Promise<boolean> | boolean {
        if (!component.exam || component.submission || component.examresult) {
            return true;
        }

        return from(this.showConfirmPopup().then((choice) => {
            if (choice) {
                component.submitExam();
            }
            return choice;
        }));
    }

    private showConfirmPopup(): Promise<boolean> {
        return new Promise((resolve) => {
            const popupRef: ComponentRef<ExamGuardPopupComponent> = createComponent(ExamGuardPopupComponent, {
                environmentInjector: this.appRef.injector
            });

            popupRef.instance.decision.subscribe((choice: boolean) => {
                resolve(choice);
                this.appRef.detachView(popupRef.hostView);
                popupRef.destroy();
            });

            this.appRef.attachView(popupRef.hostView);
            document.body.appendChild(popupRef.location.nativeElement);
        });
    }
}