import { Component, Input, input, OnInit } from '@angular/core';
import { ModuleService } from '../module.service';
import { ComponentDTO, ModuleDTO } from '../../types';
import { ComponentService } from '../../component/component.service';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-moduledetail',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './moduledetail.component.html',
  styleUrl: './moduledetail.component.css'
})
export class ModuledetailComponent implements OnInit {
  @Input("id") id: string =""; 
  module?: ModuleDTO;
  components: ComponentDTO[] = [] 

  constructor(private moduleService: ModuleService, private componentService: ComponentService){}

  ngOnInit(): void {
      this.moduleService.getSpecificModule(Number(this.id)).subscribe(
        p =>{
          this.module = p;
          console.log(this.module)
          this.getComponentsForModule();
        }
      )
    }

  getComponentsForModule(){
    if (this.module?.id) {
      this.componentService.getComponentsForSpecificModule(this.module.id).subscribe(
        p => {
          this.components = p;
          console.log(this.components);})
    }}
}
  


