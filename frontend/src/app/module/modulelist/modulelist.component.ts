import { Component, Input, OnChanges, OnInit, SimpleChange, SimpleChanges } from '@angular/core';
import { ModuleDTO, Training } from '../../types';
import { ModuleService } from '../module.service';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-modulelist',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './modulelist.component.html',
  styleUrl: './modulelist.component.css'
})

export class ModulelistComponent implements OnChanges {

  @Input() editing?: boolean = false
  @Input() training?: Training
  modules: ModuleDTO[] = [];
  userData: any = [];

  constructor(private service: ModuleService, private authService: AuthService) {

  }
  async ngOnChanges(changes: SimpleChanges): Promise<void> {
    if (changes['training'] && changes['training'].currentValue) {
      this.service.getSpecificTrainingModules(this.training?.id).subscribe({
        next: (p) => {
          this.modules = p || [];
          console.log(this.modules)
        },
        error: () => {
          this.modules = [];
        }
      })
    }
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }
}
