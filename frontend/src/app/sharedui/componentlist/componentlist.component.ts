import { Component, input, Input } from '@angular/core';
import { MediaviewComponent } from "../mediaview/mediaview.component";
import { ComponentDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-componentlist',
  standalone: true,
  imports: [MediaviewComponent, SharedModule, RouterLink],
  templateUrl: './componentlist.component.html',
  styleUrl: './componentlist.component.css'
})
export class ComponentlistComponent {
  @Input() loading?: boolean
  @Input() showComponents?: ComponentDTO[]
  @Input() edit?: boolean
  @Input() language?: string
@Input() videoPreviewUrls: { [language: string]: string } = {};
@Input() base64: boolean = false;
@Input() fix: boolean = true;


  userData: any = [];

  constructor(private authService: AuthService){}

  async ngOnInit() {

    console.log("wel "+this.base64)
      
    if (this.edit) {
      try {
        this.userData = await this.authService.getUserData();
      } catch {
        this.userData = null;
      }
    }
  }
}
