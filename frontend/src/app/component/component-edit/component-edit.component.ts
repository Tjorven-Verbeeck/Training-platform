import { Component, Input } from '@angular/core';
import { ComponentDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';
import { ComponentService } from '../component.service';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-component-edit',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './component-edit.component.html',
  styleUrl: './component-edit.component.css'
})

export class ComponentEditComponent {
  @Input("id") id: string = "";
  steps: string[] = ["BASIC_SETUP", "PREVIEW"];
  currentStep: number = 1;
  component: ComponentDTO = {} as ComponentDTO;
  saveMessage?: string;
  isSuccess?: boolean;
  loading: boolean = false;
  selectedFile: File | null = null;
  selectedImage: File | null = null;
  selectedVideo: File | null = null;
  previewUrl?: string;
  userData: any = [];

  constructor(private service: ComponentService, private router: Router, private authService: AuthService) { }

  async ngOnInit(): Promise<void> {
    this.service.getSpecificComponent(Number(this.id))
      .then((c) => {
        console.log("Fetched component:", c);
        if (c) {
          this.component.id = c.id;
          this.component.text = c.text;
          this.component.base64Media = c.base64Media;
          this.component.moduleId = c.moduleId;
        } else {
          console.error("Component is null or undefined.");
        }
      })
      .catch((error) => {
        console.error("Failed to fetch component:", error);
      });
    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  setStep(step: number): void {
    this.currentStep = step;
  }

  onImageFileSelected(event: any): void {
    this.selectedVideo = null;
    this.selectedFile = event.target.files[0];
    this.selectedImage = this.selectedFile;
    this.generatePreview(this.selectedFile);
  }

  onVideoFileSelected(event: any): void {
    this.selectedImage = null;
    this.selectedFile = event.target.files[0];
    this.selectedVideo = this.selectedFile;
    this.generatePreview(this.selectedFile);
  }

  toggleActive(event: any): void {
    this.component.active = event.target.checked;
  }

  updateComponent(): void {
    this.loading = true;
    this.saveMessage = undefined;

    const formData = new FormData();
    formData.append("component", new Blob([JSON.stringify(this.component)], { type: 'application/json' }));

    if (this.selectedImage) {
      formData.append("imageFile", this.selectedImage);
    } else if (this.selectedVideo) {
      formData.append("videoFile", this.selectedVideo);
    }

    this.service.updateComponent(formData)
      .then(() => {
        this.isSuccess = true;
        this.saveMessage = "COMPONENT_UPDATE_SUCCESS";
      })
      .catch(() => {
        this.isSuccess = false;
        this.saveMessage = "COMPONENT_UPDATE_FAILURE";
      })
      .finally(() => {
        this.loading = false;
        setTimeout(() => (this.saveMessage = undefined), 3000);
        this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-module/${this.component.moduleId}`]);
      });
  }

  generatePreview(file: File | null): void {
    if (file) {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => {
        this.previewUrl = reader.result as string;
      };
    }
  }
}
