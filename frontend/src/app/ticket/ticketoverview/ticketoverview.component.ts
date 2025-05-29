import { Component } from '@angular/core';
import { TicketService } from '../ticket.service';
import { TicketDTO } from '../../types';
import { NgClass } from '@angular/common';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-ticketoverview',
  standalone: true,
  imports: [NgClass, SharedModule],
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

  constructor(private ticketService: TicketService) {}

  async ngOnInit(){
    this.ticketService.getAllTickets().subscribe(p => {
      this.tickets = p;
      this.applyCategoryFilter(this.selectedCategory);
      this.applyCategoryFilter(this.selectedPriority);
    });
  }

  applyCombinedFilter() {
    const keyword = this.searchText?.toLowerCase() || '';
    this.showTickets = this.tickets?.filter(item => {
      const matchesCategory =
        this.selectedCategory === 'All' || item.category === this.selectedCategory.toLowerCase();
      const matchesPriority =
        this.selectedPriority === 'All' || item.priority === this.selectedPriority.toLowerCase();
      const matchesSearch =
        item.title?.toLowerCase().includes(keyword);
      return matchesCategory && matchesPriority && matchesSearch;
    }) || [];
  }

  onSearchChange() {
    this.applyCombinedFilter();
  }

  applyCategoryFilter(category: string) {
    this.selectedCategory = category;
    this.applyCombinedFilter();
  }

  applyPriorityFilter(priority: string) {
    this.selectedPriority = priority;
    this.applyCombinedFilter();
  }

}
