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
@Input() videoPreviewUrls: Record<string, string> = {};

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
  if (changes['language'] || changes['component'] || changes['base64'] || changes['videoPreviewUrls']) {
    this.setMediaUrl();
  }
}


  private setMediaUrl() {
  if (!this.component) return;

  // Convert full language name to shortLang
  if (this.language) {
    switch (this.language) {
      case 'English': this.shortLang = 'en'; break;
      case 'French': this.shortLang = 'fr'; break;
      case 'Dutch': this.shortLang = 'nl'; break;
      case 'German': this.shortLang = 'de'; break;
      default: this.shortLang = 'en'; break;
    }
  }

  // Priority 1: Use base64 preview if enabled and available
if (this.base64 && this.language && this.videoPreviewUrls?.[this.language]) {
  this.videoUrl = this.videoPreviewUrls[this.language];
  console.log("hierreerer "+this.videoUrl)
  return;
}


  // Priority 2: Fallback to video from backend service
  if (this.component.mediaType === 'video/mp4') {
    if (this.shortLang) {
      this.videoUrl = this.componentService.getVideoAdmin(this.component.id, this.shortLang);
    } else {
      this.videoUrl = this.componentService.getVideo(this.component.id);
    }
  } else {
    this.videoUrl = null;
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
