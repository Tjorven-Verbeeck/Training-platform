import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { FormsModule } from '@angular/forms';
import { ShowIfRoleDirective } from '../app/directives/showifrole.directive';

@NgModule({
  declarations: [
    ShowIfRoleDirective
  ],
  imports: [
    CommonModule,
    TranslateModule,
    FormsModule
  ],
  exports: [
    CommonModule,
    TranslateModule,
    FormsModule,
    ShowIfRoleDirective
  ]
})
export class SharedModule { }
