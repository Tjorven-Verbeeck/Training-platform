import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-personalticketoverview',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './personalticketoverview.component.html',
  styleUrl: './personalticketoverview.component.css'
})
export class PersonalticketoverviewComponent {
  userData: any = [];

  constructor(private authService: AuthService){}

  async ngOnInit(){
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }
}
