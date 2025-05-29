import { asNativeElements, Component, OnInit } from '@angular/core';
import { ComponentDTO, ModuleDTO, QuestionDTO } from '../../types';
import { ModuleService } from '../module.service';
import { NgClass } from '@angular/common';
import { ActivatedRoute, RouterModule, Router } from '@angular/router';
import { ComponentService } from '../../component/component.service';
import { SharedModule } from '../../../shared/shared.module';
import { AuthService } from '../../auth/auth.service';
import { LanguageService } from '../../language.service';
import { LanguageselectbuttonsComponent } from "../../sharedui/languageselectbuttons/languageselectbuttons.component";
import { ComponentlistComponent } from "../../sharedui/componentlist/componentlist.component";
import { QuestionlistComponent } from "../../questionlist/questionlist.component";

@Component({
  selector: 'app-modulecreation',
  standalone: true,
  imports: [NgClass, SharedModule, RouterModule, LanguageselectbuttonsComponent, ComponentlistComponent, QuestionlistComponent],
  templateUrl: './modulecreation.component.html',
  styleUrl: './modulecreation.component.css'
})
export class ModulecreationComponent implements OnInit {
  steps: string[] = ['BASIC_SETUP', 'COMPONENTS', 'QUESTIONPOOL', 'PREVIEW'];
  currentStep = 1;
  saveMessage?: string;
  isSuccess?: boolean;
  loading = false;
  trainingId?: number | null;
  userData: any = null;
  questionImages: { [key: string]: File | null } = {};
  showComponents?: ComponentDTO[] = [];
  moduleComponents: ComponentDTO[] = [];
  imagePreviewUrls: { [key: string]: string } = {};
  videoPreviewUrls: { [key: string]: string } = {};
  

  constructor(
    private moduleService: ModuleService,
    private componentService: ComponentService,
    private router: Router,
    private route: ActivatedRoute,
    private authService: AuthService,
    private languageService: LanguageService
  ) {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      this.trainingId = id ? +id : null;
      if (this.trainingId) {
        const currentModule = this.moduleService.getCurrentModule();
        if (currentModule) {
          currentModule.trainingID = this.trainingId;
        }
      }
    });
  }

  async ngOnInit(): Promise<void> {
    this.languageService.setLanguage("English");
    if (!this.moduleService.getCurrentModule()) {
      this.moduleService.setCurrentModule({} as ModuleDTO);
    }

    const mod = this.module;
    if (!mod.questions) {
      mod.questions = [];
    }

    this.loading = true;
    this.moduleComponents = this.componentService.getComponents();
    this.languageService.setFullComponentList(this.moduleComponents);

    this.languageService.showComponents$.subscribe(components => {
      this.showComponents = components;
    });

    this.loading = false;

    mod.nameEnglish = this.moduleService.getModuleName('English');
    mod.descriptionEnglish = this.moduleService.getModuleDescription('English');
    mod.nameGerman = this.moduleService.getModuleName('German');
    mod.descriptionGerman = this.moduleService.getModuleDescription('German');
    mod.nameFrench = this.moduleService.getModuleName('French');
    mod.descriptionFrench = this.moduleService.getModuleDescription('French');
    mod.nameDutch = this.moduleService.getModuleName('Dutch');
    mod.descriptionDutch = this.moduleService.getModuleDescription('Dutch');
    mod.active = this.moduleService.isModuleActive();

    try {
      this.userData = await this.authService.getUserData();
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  get module(): ModuleDTO {
    return this.moduleService.getCurrentModule()!;
  }

  setStep(step: number) {
    this.currentStep = step;
    const mod = this.module;
    this.moduleService.setModuleDetails(
      mod.nameEnglish, mod.descriptionEnglish,
      mod.nameGerman, mod.descriptionGerman,
      mod.nameFrench, mod.descriptionFrench,
      mod.nameDutch, mod.descriptionDutch,
      mod.active
    );
  }

  toggleActive(event: Event): void {
    this.module.active = (event.target as HTMLInputElement).checked;
  }

  saveModule(): void {
    if (!this.module.nameEnglish || !this.module.descriptionEnglish) {
      this.isSuccess = false;
      this.saveMessage = "TITLE_DESC_REQUIRED";
      setTimeout(() => (this.saveMessage = undefined), 3000);
      return;
    }

    this.module.questions?.forEach(question => {
      let answer = false;
      if (!question.textEnglish || question.textEnglish.trim() == '') {
        this.isSuccess = false;
        this.saveMessage = "QUESTION_IN_ENGLISH_IS_REQUIRED";
        setTimeout(() => (this.saveMessage = undefined), 3000);
        return;
      }
      if (question.options.length < 2) {
        this.isSuccess = false;
        this.saveMessage = "MINIMUM_TWO_OPTIONS_REQUIRED";
        setTimeout(() => (this.saveMessage = undefined), 3000);
        return;
      }
      question.options.forEach(option => {
        if (!option.textEnglish || option.textEnglish.trim() == '') {
          this.isSuccess = false;
          this.saveMessage = "QUESTION_OPTION_IN_ENGLISH_IS_REQUIRED";
          setTimeout(() => (this.saveMessage = undefined), 3000);
          return;
        }
        if (option.isCorrect) {
          answer = true;
        }
      });
      if (!answer) {
        this.isSuccess = false;
        this.saveMessage = "ONE_OPTION_PER_QUESTION_MUST_BE_CORRECT";
        setTimeout(() => (this.saveMessage = undefined), 3000);
        return;
      }
    });

    if (
      this.saveMessage === "QUESTION_IN_ENGLISH_IS_REQUIRED" ||
      this.saveMessage === "QUESTION_OPTION_IN_ENGLISH_IS_REQUIRED" ||
      this.saveMessage === "ONE_OPTION_PER_QUESTION_MUST_BE_CORRECT" ||
      this.saveMessage === "MINIMUM_TWO_OPTIONS_REQUIRED"
    ) {
      return;
    }

    this.loading = true;
    this.saveMessage = undefined;

    this.module.components = this.moduleComponents;

    if (this.trainingId) {
      const formData = new FormData();
      this.module.trainingID = this.trainingId;
      formData.append('module', new Blob([JSON.stringify(this.module)], { type: 'application/json' }));
      this.module.components?.forEach((component, componentIndex) => {
        this.languageService.languages.forEach((lang) => {
          const imageField = `image${lang}` as keyof ComponentDTO;
          const videoField = `video${lang}` as keyof ComponentDTO;
          if (component[imageField]) {
            formData.append(
              `componentImages[${componentIndex}][${lang}]`,
              component[imageField] as File
            );
          }
          if (component[videoField]) {
            formData.append(
              `componentVideos[${componentIndex}][${lang}]`,
              component[videoField] as File
            );
          }
        });
      });
      this.module.questions?.forEach((question, questionIndex) => {
        this.languageService.languages.forEach((lang) => {
          const imageField = `image${lang}` as keyof QuestionDTO;
          if (question[imageField]) {
            formData.append(
              `questionImages[0][${questionIndex}][${lang.toLowerCase().substring(0, 2)}]`,
              question[imageField] as File
            );
          }
        });
      });

      this.moduleService.createModule(formData)
        .then(() => {
          this.isSuccess = true;
          this.saveMessage = "MODULE_CREATE_SUCCESS";
          this.moduleService.resetModule();
          setTimeout(() => this.router.navigate([`/${this.userData.role?.toLowerCase()}/edit-training/${this.trainingId}`]), 1000);
        })
        .catch(() => {
          this.isSuccess = false;
          this.saveMessage = "MODULE_CREATE_FAILURE";
        })
        .finally(() => {
          this.componentService.clearComponents();
          this.loading = false;
          setTimeout(() => (this.saveMessage = undefined), 3000);
        });
    } else {
      this.moduleService.addModule(this.module);
      setTimeout(() => this.router.navigate(['/' + this.userData.role?.toLowerCase() + '/training-creation']), 1000);
    }
  }

  navigateToComponentCreation(): void {
    const path = [
      '/' + this.userData.role?.toLowerCase(),
      'component-creation'
    ];
    if (this.trainingId) {
      path.push(this.trainingId.toString(), (this.module.id || -1).toString());
    }
    this.router.navigate(path);
  }

  isLanguageFilled(lang: string): boolean {
    const mod = this.module;
    const nameField = mod[this.getLanguageField('name', lang)];
    const descField = mod[this.getLanguageField('description', lang)];
    return !!(nameField && descField);
  }

  getLanguageField(fieldName: string, language?: string): string {
    const key = (language || this.currentLanguage).toLowerCase();
    return `${fieldName}${key.charAt(0).toUpperCase() + key.slice(1)}`;
  }

  addQuestion(): void {
    if (!this.module.questions) this.module.questions = [];
    this.module.questions.push({
      textEnglish: '',
      textGerman: '',
      textFrench: '',
      textDutch: '',
      options: [
        { textEnglish: '', textGerman: '', textFrench: '', textDutch: '', isCorrect: false },
        { textEnglish: '', textGerman: '', textFrench: '', textDutch: '', isCorrect: false }
      ],
      previewUrls: {}
    });
  }

  get currentLanguage(): string {
    return this.languageService.currentLanguage;
  }

  generatePreview(file: File | null, language: string, type: 'image' | 'video'): void {
    if (file) {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => {
        if (type === 'image') {
          this.imagePreviewUrls[language] = reader.result as string;
        } else if (type === 'video') {
          this.videoPreviewUrls[language] = reader.result as string;
        }
      };
    } else {
      if (type === 'image') {
        this.imagePreviewUrls[language] = '';
      } else {
        this.videoPreviewUrls[language] = '';
      }
    }
  }
}