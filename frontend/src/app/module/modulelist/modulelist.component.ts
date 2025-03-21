import { Component, Input, OnChanges, OnInit, SimpleChange, SimpleChanges } from '@angular/core';
import { ModuleDTO, Training } from '../../types';
import { ModuleService } from '../module.service';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-modulelist',
  standalone: true,
  imports: [RouterLinkActive,RouterLink],
  templateUrl: './modulelist.component.html',
  styleUrl: './modulelist.component.css'
})
export class ModulelistComponent implements OnChanges {

@Input() editing? : boolean = false
@Input() training?: Training 
modules :ModuleDTO[] = [];

constructor(private service: ModuleService ){

}
ngOnChanges(changes: SimpleChanges): void {
  if (changes['training'] && changes['training'].currentValue) {
    this.service.getSpecificTrainingModules(this.training?.id).subscribe( {
      next: (p) => {
      this.modules = p || []; 
    },
    error: () => {
      this.modules = []; 
    }})}
}
}
