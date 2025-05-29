import { Injectable } from '@angular/core';
import { TicketDTO} from '../types';
import { lastValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class TicketService {
  private apiUrl = `${environment.apiUrl}/help/new`;

  constructor(private http: HttpClient) {}

  async saveTicket(ticket: TicketDTO, userId: String): Promise<TicketDTO> { 
      try {
        const payload = {
          ...ticket,
          userId
        };
        return await lastValueFrom(this.http.post<TicketDTO>(
          this.apiUrl,
          payload,
          { headers: { 'Content-Type': 'application/json' } }
        ));
      } catch (error) {
        console.error("Error saving ticket:", error);
        throw new Error("Failed to save ticket");
      }
    }
}
