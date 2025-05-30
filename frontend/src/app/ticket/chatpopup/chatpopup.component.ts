import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TicketService } from '../ticket.service';
import { ResponseDTO, CreateResponseDTO } from '../../types';
import { CommonModule, NgClass } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../auth/auth.service';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-chatpopup',
  standalone: true,
  imports: [CommonModule, FormsModule, SharedModule],
  templateUrl: './chatpopup.component.html',
  styleUrl: './chatpopup.component.css'
})
export class ChatpopupComponent implements OnInit {

  @Output() closed = new EventEmitter<void>();
  @Input() ticketId!: number;
  @Input()ticketName! : string;
  @Input() currentUserId!: string;
  responses: ResponseDTO[] = [];
  newMessage: string = '';
  loading = false;
  userData: any = [];

  constructor(private ticketService: TicketService, private authService: AuthService) {}

  async ngOnInit(): Promise<void> {
     this.userData = await this.authService.getUserData();
    this.loadResponses();
  }

  loadResponses(): void {
    this.ticketService.getTicketResponses(this.ticketId).subscribe(res => {
      this.responses = res.sort((a, b) =>
        new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime()
      );
    });
  }

  sendMessage(): void {
    if (!this.newMessage.trim()) return;

    const payload: CreateResponseDTO = {
      message: this.newMessage,
      senderUserId: this.currentUserId
    };

    this.loading = true;
    this.ticketService.sendTicketResponse(this.ticketId, payload).subscribe({
      next: (response) => {
        this.responses.push(response);
        this.newMessage = '';
        this.loading = false;
      },
      error: () => {
        alert('Failed to send message.');
        this.loading = false;
      }
    });
  }


close(): void {
  this.closed.emit();
}

}
