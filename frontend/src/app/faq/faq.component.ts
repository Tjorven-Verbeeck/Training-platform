import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { FaqService } from './faq.service';
import { ReactiveFormsModule } from '@angular/forms';
import { Faq } from '../types';
import { CommonModule } from '@angular/common';
import { SharedModule } from '../../shared/shared.module';
import { AuthService } from '../auth/auth.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-faq',
  templateUrl: './faq.component.html',
  styleUrls: ['./faq.component.css'],
  imports: [ReactiveFormsModule, CommonModule, SharedModule],
  standalone: true
})

export class FaqComponent implements OnInit {
  userData: any = [];
  faqs: Faq[] = [];
  faqForm: FormGroup;
  loading = false;

  constructor(private faqService: FaqService, private fb: FormBuilder, private authService: AuthService, private translate: TranslateService) {
    this.faqForm = this.fb.group({
      faqEnglish: ['', Validators.required],
      answerEnglish: ['', Validators.required],
      faqDutch: [''],
      answerDutch: [''],
      faqFrench: [''],
      answerFrench: [''],
      faqGerman: [''],
      answerGerman: ['']
    });
  }

  languages = ['en', 'nl', 'fr', 'de'];
  selectedLang = 'en';
  showModal = false;
  currentLang: string = 'en';
  editingFaqId: number | null = null;

getLangLabel(lang: string): string {
  switch (lang) {
    case 'en': return 'English';
    case 'nl': return 'Dutch';
    case 'fr': return 'French';
    case 'de': return 'German';
    default: return lang;
  }
}

  async ngOnInit() {
    this.loadFaqs();
    try {
      this.currentLang = this.translate.currentLang || this.translate.defaultLang || 'en';
      this.translate.onLangChange.subscribe(event => {
        this.currentLang = event.lang;
      });
      this.userData = await this.authService.getUserData();
      console.log("USEDATA", this.userData);
    } catch (error) {
      console.error('Error fetching user data:', error);
      this.userData = null;
    }
  }

  loadFaqs(): void {
    this.loading = true;
    this.faqService.getAllFaqs().subscribe({
      next: (data) => {
        this.faqs = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.faqForm.invalid) return;

    const faqData: Faq = this.faqForm.value;

    if (this.editingFaqId !== null) {
      this.faqService.updateFaq(this.editingFaqId, faqData).subscribe({
        next: (updatedFaq) => {
          const index = this.faqs.findIndex(f => f.id === this.editingFaqId);
          if (index !== -1) this.faqs[index] = updatedFaq;
          this.editingFaqId = null;
          this.faqForm.reset();
          this.showModal = false;
        }
      });
    } else {
      this.faqService.createFaq(faqData).subscribe({
        next: (createdFaq) => {
          this.faqs.push(createdFaq);
          this.faqForm.reset();
          this.showModal = false;
        }
      });
    }
  }

  deleteFaq(id: number): void {
    this.faqService.deleteFaq(id).subscribe({
      next: () => {
        this.faqs = this.faqs.filter(f => f.id !== id);
      }
    });
  }

  editFaq(faq: Faq): void {
    this.editingFaqId = faq.id!;
    this.selectedLang = 'en';
    this.faqForm.patchValue(faq);
    this.showModal = true;
  }
}
