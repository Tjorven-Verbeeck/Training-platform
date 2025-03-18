import { Component, Input } from '@angular/core';
import { ComponentDTO } from '../../types';

@Component({
  selector: 'app-component-edit',
  standalone: true,
  imports: [],
  templateUrl: './component-edit.component.html',
  styleUrl: './component-edit.component.css'
})
export class ComponentEditComponent {
    @Input("id") id: string =""; 
    steps: string[] = ["BASIC_SETUP", "PREVIEW"]
    currentStep: number = 1
    component : ComponentDTO = {} as ComponentDTO
    saveMessage?: string
    isSuccess?: boolean
    loading: boolean = false;
    selectedFile: File | null = null;
    selectedImage: File | null = null;
    selectedVideo: File | null = null;
    previewUrl?: string;
}
