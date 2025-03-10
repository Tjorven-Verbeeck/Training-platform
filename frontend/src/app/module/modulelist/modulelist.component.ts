import { Component, Input, OnChanges, OnInit, SimpleChange, SimpleChanges } from '@angular/core';
import { Module, Training } from '../../types';
import { ModuleService } from '../module.service';

@Component({
  selector: 'app-modulelist',
  standalone: true,
  imports: [],
  templateUrl: './modulelist.component.html',
  styleUrl: './modulelist.component.css'
})
export class ModulelistComponent implements OnChanges {

@Input() training?: Training 
modules :Module[] = [];

constructor(private service: ModuleService ){

}
ngOnChanges(changes: SimpleChanges): void {
  if (changes['training'] && changes['training'].currentValue) {
    this.service.getModules(this.training?.id).subscribe( {
      next: (p) => {
      this.modules = p || []; 
    },
    error: () => {
      this.modules = []; 
    }})}
}
}
