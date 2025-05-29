import { Component } from '@angular/core';
import { AuthService } from '../../auth/auth.service';
import { RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-ticketcreation',
  standalone: true,
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './ticketcreation.component.html',
  styleUrl: './ticketcreation.component.css'
})
export class TicketcreationComponent {
  userData: any = [];
  ticketForm: FormGroup;
  
  constructor(private fb: FormBuilder, private authService: AuthService) {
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
    if (this.ticketForm.valid) {
      const ticketData = this.ticketForm.value;
      console.log('Ticket Submitted:', ticketData);
      // TODO: Send to backend API
    }
  }
}
