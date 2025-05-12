import { Component, Input, OnInit } from '@angular/core';
import { ModuleService } from '../module.service';
import { ComponentDTO, ModuleDTO } from '../../types';
import { ComponentService } from '../../component/component.service';
import { SharedModule } from '../../../shared/shared.module';
import { MediaviewComponent } from "../../sharedui/mediaview/mediaview.component";
import { LanguageService } from '../../language.service';
import { LanguageselectbuttonsComponent } from "../../sharedui/languageselectbuttons/languageselectbuttons.component";
import { ComponentlistComponent } from "../../sharedui/componentlist/componentlist.component";

@Component({
  selector: 'app-moduledetail',
  standalone: true,
  imports: [SharedModule, LanguageselectbuttonsComponent, ComponentlistComponent],
  templateUrl: './moduledetail.component.html',
  styleUrl: './moduledetail.component.css'
})
export class ModuledetailComponent implements OnInit {
  @Input("id") id: string = ""; 
  module?: ModuleDTO;
  components: ComponentDTO[] = []; 
  showComponents?: ComponentDTO[] = [];

  constructor(private moduleService: ModuleService, private componentService: ComponentService, private languageService: LanguageService) {}

  ngOnInit(): void {
    this.moduleService.getSpecificModule(Number(this.id)).subscribe(p => {
      this.module = p;
      console.log("Module:", this.module);
      this.languageService.setLanguage(this.languageService.currentLanguage);
      this.getComponentsForModule();
      this.languageService.showComponents$.subscribe(components => {
        this.showComponents = components;
        console.log("Received updated components:", components);
      });
    });
  }

  loading: boolean = true; 

  getComponentsForModule() {
    if (this.module?.id) {
      this.loading = true;
      this.componentService.getComponentsForSpecificModule(this.module.id).subscribe(
        p => {
          this.components = p;
          this.languageService.updateShowComponents(this.components);
          this.loading = false; 
        },
        error => {
          console.error("Error loading components", error);
          this.loading = false; 
        }
      );
    }
  }

  getModuleName(): string {
    const nameKey = `name${this.languageService.currentLanguage}`;
    const nameValue = this.module?.[nameKey];
  
    if (nameValue === undefined || nameValue.trim() === '') {
      return "No name available";
    }
  
    return nameValue;
  }
  
  getModuleDescription(): string {
    const descKey = `description${this.languageService.currentLanguage}`;
    const descValue = this.module?.[descKey];
  
    if (descValue === undefined || descValue.trim() === '') {
      return "No description available";
    }
  
    return descValue;
  }
  
}
