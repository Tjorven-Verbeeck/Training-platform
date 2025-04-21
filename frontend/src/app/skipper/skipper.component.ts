import { Component } from '@angular/core';
import { SkipperService } from './skipper.service';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { Skipper } from '../types';


@Component({
  selector: 'app-skipper',
  standalone: true,
  imports: [],
  templateUrl: './skipper.component.html',
  styleUrl: './skipper.component.css'
})
export class SkipperComponent {
  skippers: Skipper[] | undefined;
  userData: any = [];

  constructor(private service: SkipperService, private authService: AuthService){
        }

  async ngOnInit() {
    this.service.getAllSkipper().subscribe(p =>{
      this.skippers = p
    })
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }
}
