import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../shared/shared.module';

@Component({
  standalone: true,
  selector: 'app-confirm-popup',
  imports: [CommonModule, SharedModule],
  template: `
    <div class="fixed top-0 right-0 bottom-0 left-0 z-50 flex items-center justify-center backdrop-blur-sm">
      <div class="bg-white rounded-2xl shadow-xl p-6 w-full max-w-sm text-center space-y-6">
        <p class="text-gray-600">
          {{ message | translate }}
        </p>
        <div class="flex justify-center space-x-4">
          <button
            (click)="confirm(true)"
            class="px-4 py-2 bg-periskal-primary text-white rounded hover:bg-periskal-hover transition"
          >
            {{ confirmText | translate }}
          </button>
          <button
            (click)="confirm(false)"
            class="px-4 py-2 bg-gray-300 text-gray-800 rounded hover:bg-gray-400 transition"
          >
            {{ cancelText | translate }}
          </button>
        </div>
      </div>
    </div>
  `
})
export class ConfirmPopupComponent {
  @Input() message: string = '';
  @Input() confirmText: string = '';
  @Input() cancelText: string = '';
  @Output() decision = new EventEmitter<boolean>();

  confirm(choice: boolean) {
    this.decision.emit(choice);
  }
}