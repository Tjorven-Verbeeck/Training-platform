import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-imagewithpopup',
  standalone: true,
  imports: [],
  templateUrl: './imagewithpopup.component.html',
  styleUrl: './imagewithpopup.component.css'
})
export class ImagewithpopupComponent {
  @Input() image?: string | null

  showPopup = false;

  openImagePopup() {
    this.showPopup = true;
  }

  closeImagePopup() {
    this.showPopup = false;
  }
}
