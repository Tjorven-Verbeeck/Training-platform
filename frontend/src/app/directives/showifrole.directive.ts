import { Directive, ElementRef, Input, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';

@Directive({
  selector: '[appShowIfRole]'
})
export class ShowIfRoleDirective implements OnInit {
  userData: any = [];
  @Input('appShowIfRole') allowedRoles: string[] = [];

  constructor(private el: ElementRef, private authService: AuthService) {}

  async ngOnInit() {
    try {
      const userData = await this.authService.getUserData(); // Await the async function

      if (!this.allowedRoles.includes(userData.role)) {
        this.el.nativeElement.style.display = 'none'; // Hide element if role is not allowed
      }
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.el.nativeElement.style.display = 'none'; // Hide element on error
    }
  }
}
