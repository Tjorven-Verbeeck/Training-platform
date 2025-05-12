import { Component, Input } from '@angular/core';
import { ImagewithpopupComponent } from "../imagewithpopup/imagewithpopup.component";
import { ComponentDTO } from '../../types';

@Component({
  selector: 'app-mediaview',
  standalone: true,
  imports: [ImagewithpopupComponent],
  templateUrl: './mediaview.component.html',
  styleUrl: './mediaview.component.css'
})
export class MediaviewComponent {
  @Input() component?: ComponentDTO | null

  ngOnInit(){
    console.log(this.component)
  }
}
