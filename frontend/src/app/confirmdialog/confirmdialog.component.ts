import { Component, EventEmitter, Input, Output } from '@angular/core';
import { ConfirmResult } from '../types';

@Component({
  selector: 'app-confirmdialog',
  standalone: true,
  imports: [],
  templateUrl: './confirmdialog.component.html',
  styleUrl: './confirmdialog.component.css'
})
export class ConfirmdialogComponent {

  @Input() title: string = 'Confirm';
  @Input() message: string = 'Are you sure?';
  @Input() isOpen: boolean = false;
  @Output() confirmed = new EventEmitter<ConfirmResult>();
  @Input() itemId?: number ;

  confirm() {
    this.isOpen = false;
    this.confirmed.emit({ confirmed: true, id: this.itemId });
  }

  cancel() {
    this.isOpen = false;
    this.confirmed.emit({ confirmed: false, id: this.itemId });
  }

}
