import { Component } from '@angular/core';
import { TicketService } from '../ticket.service';
import { TicketDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { TicketState } from '../../enums';
import { TicketCardComponent } from "../ticketcard/ticketcard.component";
import { DragDropModule } from '@angular/cdk/drag-drop';
import { CdkDragDrop, transferArrayItem } from '@angular/cdk/drag-drop';
import { AuthService } from '../../auth/auth.service';
import { ChatpopupComponent } from '../chatpopup/chatpopup.component';

@Component({
  selector: 'app-ticketoverview',
  standalone: true,
  imports: [SharedModule, TicketCardComponent, DragDropModule, ChatpopupComponent],
  templateUrl: './ticketoverview.component.html',
  styleUrl: './ticketoverview.component.css'
})
export class TicketoverviewComponent {
  categories: string[] = ["All", "Training", "Certificate", "Finance", "Other"];
  selectedCategory: string = "All";
  tickets: TicketDTO[] = [];
  searchText: string = '';
  ticketsNew: TicketDTO[] = [];
  ticketsInProgress: TicketDTO[] = [];
  ticketsSolved: TicketDTO[] = [];
  TicketState = TicketState;

  chatOpen = false;
selectedTicketId?: number;
currentUserId!: string;
selectedTicketName!: string;

  constructor(private ticketService: TicketService, private authService: AuthService) {}

  async ngOnInit(){

this.authService.getUserData().then(user => {
  this.currentUserId = user.userId;
});

    this.ticketService.getAllTickets().subscribe(p => {
      this.tickets = p;
      this.applyCategoryFilter(this.selectedCategory);
    });
  }

  applyCombinedFilter() {
  const keyword = this.searchText?.toLowerCase() || '';
  const filtered = this.tickets.filter(item => {
    const matchesCategory =
      this.selectedCategory === 'All' || item.category?.toLowerCase() === this.selectedCategory.toLowerCase();
    const matchesSearch = item.title?.toLowerCase().includes(keyword);
    return matchesCategory && matchesSearch;
  });

  this.ticketsNew = filtered.filter(t => t.state === TicketState.NEW);
  this.ticketsInProgress = filtered.filter(t => t.state === TicketState.IN_PROGRESS);
  this.ticketsSolved = filtered.filter(t => t.state === TicketState.SOLVED);
}


  onSearchChange() {
    this.applyCombinedFilter();
  }

  applyCategoryFilter(category: string) {
    this.selectedCategory = category;
    this.applyCombinedFilter();
  }

  
  trackById(index: number, item: TicketDTO): number {
  return item.id as number;
}

  onDrop(
    event: CdkDragDrop<TicketDTO[]>,
    newState: TicketState.NEW | TicketState.IN_PROGRESS | TicketState.SOLVED
  ) {
    if (event.previousContainer === event.container) return;

    const movedTicket = event.previousContainer.data[event.previousIndex];

    movedTicket.state = newState;

    transferArrayItem(
      event.previousContainer.data,
      event.container.data,
      event.previousIndex,
      event.currentIndex
    );

    this.ticketService.updateTicketState(movedTicket.id as number, newState).subscribe({
      next: () => console.log(`Updated ticket ${movedTicket.id} to ${newState}`),
      error: err => console.error('Failed to update ticket state', err)
    });
  }

    openChat(ticketId: number, name: string) {
    this.selectedTicketId = ticketId;
    this.selectedTicketName = name;
    this.chatOpen = true;
  }
}
