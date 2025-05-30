import { Component } from '@angular/core';
import { TicketService } from '../ticket.service';
import { TicketDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { TicketState } from '../../enums';
import { TicketCardComponent } from "../ticketcard/ticketcard.component";


@Component({
  selector: 'app-ticketoverview',
  standalone: true,
  imports: [SharedModule, TicketCardComponent],
  templateUrl: './ticketoverview.component.html',
  styleUrl: './ticketoverview.component.css'
})
export class TicketoverviewComponent {
  categories: string[] = ["All", "Training", "Certificate", "Finance", "Other"];
  priorities: string[] = ["All", "High", "Medium", "Low"]
  selectedCategory: string = "All";
  selectedPriority: string = "All"
  tickets: TicketDTO[] = [];
  searchText: string = '';
  showTickets: TicketDTO[] = [];
  ticketsNew: TicketDTO[] = [];
  ticketsInProgress: TicketDTO[] = [];
  ticketsSolved: TicketDTO[] = [];


  constructor(private ticketService: TicketService) {}

  async ngOnInit(){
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
    const matchesPriority =
      this.selectedPriority === 'All' || item.priority?.toLowerCase() === this.selectedPriority.toLowerCase();
    const matchesSearch = item.title?.toLowerCase().includes(keyword);
    return matchesCategory && matchesPriority && matchesSearch;
  });

  this.ticketsNew = filtered.filter(t => t.state === TicketState.NEW);
  this.ticketsInProgress = filtered.filter(t => t.state === TicketState.IN_PROGRESS);
  this.ticketsSolved = filtered.filter(t => t.state === TicketState.SOLVED);

  this.showTickets = filtered; // Optional: keep for legacy use
}


  onSearchChange() {
    this.applyCombinedFilter();
  }

  applyCategoryFilter(category: string) {
    this.selectedCategory = category;
    this.applyCombinedFilter();
  }
}
