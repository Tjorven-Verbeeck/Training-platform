import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { TicketDTO } from '../../types';
import { TicketService } from '../ticket.service';
import { SharedModule } from '../../../shared/shared.module';
import { ChatpopupComponent } from '../chatpopup/chatpopup.component';

@Component({
  selector: 'app-personalticketoverview',
  standalone: true,
  imports: [RouterLink, SharedModule, ChatpopupComponent],
  templateUrl: './personalticketoverview.component.html',
  styleUrl: './personalticketoverview.component.css'
})
export class PersonalticketoverviewComponent {
  userData: any = [];
  myTickets: TicketDTO[] = [];
  categories: string[] = ["All", "Training", "Certificate", "Finance", "Other"];
  selectedCategory: string = "All";
  searchText: string = '';
  showTickets: TicketDTO[] = [];

  chatOpen: boolean = false;
  selectedTicketId!: number;
  selectedTicketName!: string;

  constructor(private authService: AuthService, private ticketService: TicketService){}

  async ngOnInit(){
    try {
      this.userData = await this.authService.getUserData();
      this.ticketService.getMyTicket().subscribe(p =>{
        this.myTickets = p
        this.applyCategoryFilter(this.selectedCategory);
      })
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }


  applyCombinedFilter() {
    const keyword = this.searchText?.toLowerCase() || '';
    this.showTickets = this.myTickets?.filter(item => {
      const matchesCategory =
        this.selectedCategory === 'All' || item.category === this.selectedCategory.toLowerCase();
      const matchesSearch =
        item.title?.toLowerCase().includes(keyword);
      return matchesCategory  && matchesSearch;
    }) || [];
  }

  onSearchChange() {
    this.applyCombinedFilter();
  }

  applyCategoryFilter(category: string) {
    this.selectedCategory = category;
    this.applyCombinedFilter();
  }
    openChat(ticket: TicketDTO) {
    this.selectedTicketId = ticket.id!;
    this.selectedTicketName = ticket.title;
    this.chatOpen = true;
  }
}
