import { Component, EventEmitter, Output } from '@angular/core';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-createexampopup',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './createexampopup.component.html',
  styleUrl: './createexampopup.component.css'
})
export class CreateexampopupComponent {
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';
  @Output() decision = new EventEmitter<boolean>();

  setLanguage(language: string) {
    this.currentLanguage = language;
  }

  confirm(choice: boolean) {
    this.decision.emit(choice);
  }
}
