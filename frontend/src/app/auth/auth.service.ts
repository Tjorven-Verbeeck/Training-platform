import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
    accountType = "admin";

    constructor() { }
    
    // this method will change the account type based on the login
    isAuthenticated(){
    return this.accountType;
  }
}
