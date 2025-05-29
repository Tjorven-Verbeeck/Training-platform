import { Component } from '@angular/core';
import { TicketService } from '../ticket.service';
import { TicketDTO } from '../../types';
import { NgClass } from '@angular/common';

@Component({
  selector: 'app-ticketoverview',
  standalone: true,
  imports: [NgClass],
  templateUrl: './ticketoverview.component.html',
  styleUrl: './ticketoverview.component.css'
})
export class TicketoverviewComponent {
  tickets: TicketDTO[] = [];

  constructor(private ticketService: TicketService) {}

  async ngOnInit(){
    this.ticketService.getAllTickets().subscribe(p => {
      this.tickets = p;
      console.log(this.tickets)
    });
  }
}
