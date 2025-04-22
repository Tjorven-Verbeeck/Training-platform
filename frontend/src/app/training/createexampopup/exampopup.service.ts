import { ApplicationRef, ComponentRef, Injectable, Injector } from '@angular/core';
import { createComponent } from '@angular/core';
import { CreateexampopupComponent } from './createexampopup.component';

@Injectable({ providedIn: 'root' })
export class ExamPopupService {
  constructor(private injector: Injector, private appRef: ApplicationRef) {}

  showConfirmPopup(): Promise<boolean> {
    return new Promise((resolve) => {
      const popupRef: ComponentRef<CreateexampopupComponent> = createComponent(CreateexampopupComponent, {
        environmentInjector: this.appRef.injector,
        elementInjector: this.injector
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
