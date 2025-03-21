import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, Router } from '@angular/router';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  userData: any = [];

  constructor(private authService: AuthService, private router: Router) {}

  async canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): Promise<boolean> { 
    const token = this.authService.getToken();

    const expectedRoles: string[] = route.data['expectedRoles'] || [];

    try {
      const data = await this.authService.getUserData();

      if (!data) {
        this.router.navigate(['/login']);
        return false;
      }

      this.userData = data;

      if (expectedRoles.includes(this.userData.role)) {
        return true;
      }

      switch (this.userData.role) {
        case "Support":
          this.router.navigate(['/support/training-overview']);
          break;
        case "Fleetmanager":
          this.router.navigate(['/fleetmanager/training-overview']);
          break;
        case "Skipper":
          this.router.navigate(['/skipper/training-overview']);
          break;
        default:
          console.log("check");
          console.log(this.userData);
      }

      return false;
    } catch (err) {
      console.error('Error fetching user data:', err);
      this.router.navigate(['/login']);
      return false;
    }
  }
}
