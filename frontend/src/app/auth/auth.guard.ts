import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, Router} from '@angular/router';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})

export class AuthGuard implements CanActivate {
  userData: any = [];

  constructor(private authService: AuthService, private router: Router){};
  
  canAccess(route: ActivatedRouteSnapshot, state: RouterStateSnapshot):boolean {
    const expectedRoles: string[] = route.data['expectedRoles'] || [];
    this.userData = this.authService.getUserData();

    if (expectedRoles.includes(this.userData.role)) {
      return true;
    } else if (this.userData.role == "helpdesk"){
      this.router.navigate(['/helpdesk/training-overview']);
      return false
    } else if (this.userData.role == "fleetmanager") {
      this.router.navigate(["/fleetmanager/training-overview"]);
      return false
    } else if (this.userData.role == "skipper") {
      this.router.navigate(["/skipper/training-overview"]);
      return false
    } else {
      // redirect to base page
      return false  
    }
  }

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean {
    const token = this.authService.getToken();
    if (!token) {
      this.router.navigate(['/login']);
      return false;
    }
    return true;
  }
}
