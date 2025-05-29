import { Component, EventEmitter, Output } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-exam-guard-popup',
  standalone: true,
  imports: [SharedModule, CommonModule],
  template: `
    <div class="fixed top-0 right-0 bottom-0 left-0 z-50 flex items-center justify-center backdrop-blur-sm">
      <div class="bg-white rounded-2xl shadow-xl p-6 w-full max-w-sm text-center space-y-6">
        <p class="text-gray-600">
          {{ "ARE_YOU_SURE_LEAVE_EXAM" | translate }}
        </p>
        <div class="flex justify-center space-x-4">
          <button
            (click)="confirm(true)"
            class="px-4 py-2 bg-periskal-primary text-white rounded hover:bg-periskal-hover transition"
          >
            {{ "YES_SUBMIT_EXAM" | translate }}
          </button>
          <button
            (click)="confirm(false)"
            class="px-4 py-2 bg-gray-300 text-gray-800 rounded hover:bg-gray-400 transition"
          >
            {{ "NO_STAY" | translate }}
          </button>
        </div>
      </div>
    </div>
  `
})

export class ExamGuardPopupComponent {
  @Output() decision = new EventEmitter<boolean>();

  confirm(choice: boolean) {
    this.decision.emit(choice);
  }
}