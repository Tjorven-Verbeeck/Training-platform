import { Directive, ElementRef, Input, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';

@Directive({
  selector: '[appShowIfRole]'
})
export class ShowIfRoleDirective implements OnInit {
  userData: any = [];
  @Input('appShowIfRole') allowedRoles: string[] = [];

  constructor(private el: ElementRef, private authService: AuthService) {}

  ngOnInit() {
    this.userData = this.authService.getUserData();
    if (!this.allowedRoles.includes(this.userData.role)) {
      this.el.nativeElement.style.display = 'none';
    }
  }
}
