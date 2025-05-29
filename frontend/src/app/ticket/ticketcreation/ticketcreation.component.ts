import { ChangeDetectorRef, Component } from '@angular/core';
import { AuthService } from '../../auth/auth.service';
import { RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TicketService } from '../ticket.service';
import { SharedModule } from '../../../shared/shared.module';
import { NgClass } from '@angular/common';

@Component({
  selector: 'app-ticketcreation',
  standalone: true,
  imports: [NgClass, SharedModule,RouterLink, ReactiveFormsModule],
  templateUrl: './ticketcreation.component.html',
  styleUrl: './ticketcreation.component.css'
})
export class TicketcreationComponent {
  messages: string[] = ["TITLE_REQUIRED", "CATEGORY_REQUIRED", "TICKET_CREATED_SUCCESFULLY"];
  saveMessage?: string;
  isSuccess?: boolean;
  userData: any = [];
  ticketForm: FormGroup;
  
  constructor(private fb: FormBuilder, private authService: AuthService, private ticketService: TicketService, private cdr: ChangeDetectorRef) {
    this.ticketForm = this.fb.group({
      title: ['', Validators.required],
      description: [''],
      category: ['', Validators.required],
      priority: ['medium', Validators.required],
    });
  }

  async ngOnInit(){
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  get title() {
    return this.ticketForm.get('title')!;
  }

  onSubmit() {
    if (this.title.invalid) {
      this.isSuccess = false;
      this.saveMessage = this.messages[0];
      this.cdr.detectChanges();
      setTimeout(() => (this.saveMessage = undefined, this.cdr.detectChanges()), 3000);
      return;
    }
    if (this.ticketForm.get('category')) {
      this.isSuccess = false;
      this.saveMessage = this.messages[1];
      this.cdr.detectChanges();
      setTimeout(() => (this.saveMessage = undefined, this.cdr.detectChanges()), 3000);
      return;
    }

    if (this.ticketForm.valid) {
      this.isSuccess = true;
      this.saveMessage = this.messages[2];
      setTimeout(() => (this.saveMessage = undefined), 3000);
      const ticketData = this.ticketForm.value;
      console.log('Ticket Submitted:', ticketData);
      this.ticketService.saveTicket(ticketData, this.userData.userId)
    }
  }
}
