import { Component, Input } from '@angular/core';
import { TicketDTO } from '../../types';
import { NgClass } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-ticket-card',
  standalone: true,
  templateUrl: './ticketcard.component.html',
  styleUrls: ['./ticketcard.component.css'],
  imports: [NgClass, TranslateModule]
})
export class TicketCardComponent {
  @Input() ticket!: TicketDTO;
}
