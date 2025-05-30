import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { TicketDTO } from '../../types';
import { TicketService } from '../ticket.service';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-personalticketoverview',
  standalone: true,
  imports: [RouterLink, SharedModule],
  templateUrl: './personalticketoverview.component.html',
  styleUrl: './personalticketoverview.component.css'
})
export class PersonalticketoverviewComponent {
  userData: any = [];
  myTickets: TicketDTO[] = [];

  constructor(private authService: AuthService, private ticketService: TicketService){}

  async ngOnInit(){
    try {
      this.userData = await this.authService.getUserData();
      this.ticketService.getMyTicket().subscribe(p =>{
        this.myTickets = p
        console.log(this.myTickets);
      })
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }


  
}
