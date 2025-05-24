import { Component, Input } from '@angular/core';
import { ImagewithpopupComponent } from "../imagewithpopup/imagewithpopup.component";
import { ComponentDTO } from '../../types';
import { ComponentService } from '../../component/component.service';

@Component({
  selector: 'app-mediaview',
  standalone: true,
  imports: [ImagewithpopupComponent],
  templateUrl: './mediaview.component.html',
  styleUrl: './mediaview.component.css'
})
export class MediaviewComponent {
  @Input() component?: ComponentDTO | null
  @Input() language?: string
  videoUrl: string | null = null;
  constructor(private componentService: ComponentService){}

  ngOnInit(){
    console.log(this.component)
      this.videoUrl = this.componentService.getVideo(this.component!.id);
      
    //  this.componentService.getVideo(this.component!.id).subscribe({
    //     next: (url) => {
    //       this.videoUrl = url;
    //     },
    //     error: (err) => {
    //       console.error('Error fetching video URL:', err);
          
    //     }
    //   });
  }

  get media(): string | null {
    if (!this.component) return null;

    switch (this.language) {
      case 'English':
        return this.component.base64MediaEnglish || null;
      case 'Dutch':
        return this.component.base64MediaDutch || null;
      case 'French':
        return this.component.base64MediaFrench || null;
      case 'German':
        return this.component.base64MediaGerman || null;
      default:
        return this.component.base64Media || null;
    }
  }
  disableRightClick(event: MouseEvent) {
  event.preventDefault();
}

}
