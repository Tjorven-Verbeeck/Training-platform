import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, Router} from '@angular/router';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})

export class AuthGuard implements CanActivate {

  constructor(private authService: AuthService, private router: Router){};
  
  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot):boolean {
    const expectedRoles: string[] = route.data['expectedRoles'] || [];
    let accountType = this.authService.isAuthenticated();

    if (expectedRoles.includes(accountType)) {
      return true;
    } else if (accountType == "helpdesk"){
      this.router.navigate(['/helpdesk/training-overview']);
      return false
    } else if (accountType == "fleetmanager") {
      this.router.navigate(["/fleetmanager/training-overview"]);
      return false
    } else if (accountType == "skipper") {
      this.router.navigate(["/skipper/training-overview"]);
      return false
    } else {
      // redirect to base page
      return false  
    }
  }
  
}
