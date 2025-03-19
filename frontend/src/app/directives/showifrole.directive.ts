import { Directive, ElementRef, Input, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';

@Directive({
  selector: '[appShowIfRole]'
})
export class ShowIfRoleDirective implements OnInit {
  @Input('appShowIfRole') allowedRoles: string[] = [];

  constructor(private el: ElementRef, private authService: AuthService) {}

  ngOnInit() {
    const userRole = this.authService.isAuthenticated();
    if (!this.allowedRoles.includes(userRole)) {
      this.el.nativeElement.style.display = 'none';
    }
  }
}
