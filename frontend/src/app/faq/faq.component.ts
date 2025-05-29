import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { FaqService } from './faq.service';
import { ReactiveFormsModule } from '@angular/forms';
import { Faq } from '../types';

@Component({
  selector: 'app-faq',
  templateUrl: './faq.component.html',
  styleUrls: ['./faq.component.css'],
  imports: [ReactiveFormsModule],
  standalone: true
})

export class FaqComponent implements OnInit {

  faqs: Faq[] = [];
  faqForm: FormGroup;
  loading = false;

  constructor(private faqService: FaqService, private fb: FormBuilder) {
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

  ngOnInit(): void {
    this.loadFaqs();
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

    const newFaq: Faq = this.faqForm.value;
    this.faqService.createFaq(newFaq).subscribe({
      next: (createdFaq) => {
        this.faqs.push(createdFaq);
        this.faqForm.reset();
      }
    });
  }

  deleteFaq(id: number): void {
    this.faqService.deleteFaq(id).subscribe({
      next: () => {
        this.faqs = this.faqs.filter(f => f.id !== id);
      }
    });
  }
}
