import { Injectable } from '@angular/core';
import { TicketDTO} from '../types';
import { lastValueFrom, Observable} from 'rxjs';
import { environment } from '../../environments/environment';
import { HttpClient} from '@angular/common/http';
import { TicketState } from '../enums';

@Injectable({
  providedIn: 'root'
})
export class TicketService {
  private apiUrl = `${environment.apiUrl}/help`;

  constructor(private http: HttpClient) {}

  async saveTicket(ticket: TicketDTO, userId: String): Promise<TicketDTO> { 
      try {
        const payload = {
          ...ticket,
          userId
        };
        return await lastValueFrom(this.http.post<TicketDTO>(
          this.apiUrl + "/new",
          payload,
          { headers: { 'Content-Type': 'application/json' } }
        ));
      } catch (error) {
        console.error("Error saving ticket:", error);
        throw new Error("Failed to save ticket");
      }
    }
  
  getAllTickets(): Observable<TicketDTO[]> {
      return this.http.get<TicketDTO[]>(this.apiUrl);
    }

  getMyTicket(): Observable<TicketDTO[]>{
    return this.http.get<TicketDTO[]>(this.apiUrl + "/personal")
  }
  updateTicketState(id: number, state: TicketState): Observable<TicketDTO> {
    return this.http.put<TicketDTO>(this.apiUrl, { id, state });
  }

}
