import { Component, EventEmitter, Input, Output } from '@angular/core';
import { TicketDTO } from '../../types';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-ticket-card',
  standalone: true,
  templateUrl: './ticketcard.component.html',
  styleUrls: ['./ticketcard.component.css'],
  imports: [TranslateModule]
})
export class TicketCardComponent {
  @Input() ticket!: TicketDTO;
  @Output() openChat = new EventEmitter<number>();

onOpenChat() {
  this.openChat.emit(this.ticket.id!);
}
}
