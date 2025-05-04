import { Component, Input, OnInit } from '@angular/core';
import { ModuleService } from '../module.service';
import { ComponentDTO, ModuleDTO } from '../../types';
import { ComponentService } from '../../component/component.service';
import { SharedModule } from '../../../shared/shared.module';
import { ImagewithpopupComponent } from "../../sharedui/imagewithpopup/imagewithpopup.component";

@Component({
  selector: 'app-moduledetail',
  standalone: true,
  imports: [SharedModule, ImagewithpopupComponent],
  templateUrl: './moduledetail.component.html',
  styleUrl: './moduledetail.component.css'
})
export class ModuledetailComponent implements OnInit {
  @Input("id") id: string = ""; 
  module?: ModuleDTO;
  components: ComponentDTO[] = []; 
  showComponent: ComponentDTO[] = [];
  languages = ['English', 'Dutch', 'French', 'German'];
  currentLanguage = 'English';

  constructor(private moduleService: ModuleService, private componentService: ComponentService) {}

  ngOnInit(): void {
    this.moduleService.getSpecificModule(Number(this.id)).subscribe(p => {
      this.module = p;
      console.log("Module:", this.module);
      this.getComponentsForModule();
    });
  }

  loading: boolean = true; 

  getComponentsForModule() {
    if (this.module?.id) {
      this.loading = true;
      this.componentService.getComponentsForSpecificModule(this.module.id).subscribe(
        p => {
          this.components = p;
          this.setLanguage(this.currentLanguage); 
          this.loading = false; 
          console.log("Components Loaded:", this.showComponent);
        },
        error => {
          console.error("Error loading components", error);
          this.loading = false; 
        }
      );
    }
  }

  setLanguage(language: string) {
    this.currentLanguage = language;
    if (!this.components) return;

    this.showComponent = this.components.map(component => ({
      ...component,
      text: this.getTextByLanguage(component),
      base64Media: this.getMediaByLanguage(component),
      mediaType: component.mediaType  
    }));
    console.log("Updated showComponent:", this.showComponent);
  }

  getTextByLanguage(component: ComponentDTO): string {
    return component[`text${this.currentLanguage}`] ?? `No ${this.currentLanguage} text available`;
  }

  getMediaByLanguage(component: ComponentDTO): string | null {
    switch (this.currentLanguage) {
      case 'English': return component.base64MediaEnglish ?? null;
      case 'Dutch': return component.base64MediaDutch ?? null;  
      case 'German': return component.base64MediaGerman ?? null;
      case 'French': return component.base64MediaFrench ?? null;
      default: return null;
    }
  }

  getModuleName(): string {
    return this.module ? this.module[`name${this.currentLanguage}`] ?? "No name available" : "";
  }

  getModuleDescription(): string {
    return this.module ? this.module[`description${this.currentLanguage}`] ?? "No description available" : "";
  }
}
