import { Component } from '@angular/core';
import { TrainingService } from '../training.service';
import { FormsModule } from '@angular/forms';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-trainingbanner',
  templateUrl: './trainingbanner.component.html',
  styleUrl: './trainingbanner.component.css',
  standalone: true,
  imports: [FormsModule,
    NgIf
  ]
})
export class TrainingbannerComponent {

  selectedFile?: File;
  trainingId!: number; // Bind this in the UI
  uploadMessage?: string;

  constructor(private trainingService: TrainingService) {}

  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0];
  }

  uploadImage(): void {
    if (this.selectedFile && this.trainingId) {
      this.trainingService.uploadTrainingImage(this.trainingId, this.selectedFile).subscribe(
        (response) => this.uploadMessage = response,
        (error) => this.uploadMessage = 'Upload failed'
      );
    }
  }
}
