import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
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
export class MediaviewComponent implements OnInit, OnChanges {
  @Input() component?: ComponentDTO | null;
  @Input() language?: string;
  @Input() base64: boolean = false;

  videoUrl: string | null = null;
  shortLang?: string;

showVideo: boolean = true; 
onVideoError() {
  if (this.shortLang !== 'en' && this.component) {
    // Fallback to English
    this.shortLang = 'en';
    this.videoUrl = this.componentService.getVideoAdmin(this.component.id, 'en');
  } else {
    // If English fails too, hide the video
    this.showVideo = false;
  }
}


  constructor(private componentService: ComponentService) {}

  ngOnInit() {
    this.setMediaUrl();
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['language'] || changes['component']) {
      this.setMediaUrl();
    }
  }

  private setMediaUrl() {
    if (this.language != null && this.component?.mediaType === 'video/mp4') {
      console.log(this.language);
      switch (this.language) {
        case 'English': this.shortLang = 'en'; break;
        case 'French': this.shortLang = 'fr'; break;
        case 'Dutch': this.shortLang = 'nl'; break;
        case 'German': this.shortLang = 'de'; break;
      }

      this.videoUrl = this.componentService.getVideoAdmin(this.component.id, this.shortLang!);
      console.log("Updated video URL: " + this.videoUrl);
    }
    if(this.language == null){
      this.videoUrl = this.componentService.getVideo(this.component!.id)
    }
  }

  get media(): string | null {
    if (!this.component) return null;
    switch (this.language) {
      case 'English': return this.component.base64MediaEnglish || null;
      case 'Dutch': return this.component.base64MediaDutch || null;
      case 'French': return this.component.base64MediaFrench || null;
      case 'German': return this.component.base64MediaGerman || null;
      default: return this.component.base64Media || null;
    }
  }

  disableRightClick(event: MouseEvent) {
    event.preventDefault();
  }
}
