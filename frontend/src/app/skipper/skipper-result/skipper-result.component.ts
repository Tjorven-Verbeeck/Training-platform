import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { SkipperService } from '../skipper.service';
import { ExamResultDetailsDTO, ExamResultDTO } from '../../types';
import { SharedModule } from '../../../shared/shared.module';

@Component({
  selector: 'app-skipper-result',
  standalone: true,
  imports: [SharedModule],
  templateUrl: './skipper-result.component.html',
  styleUrl: './skipper-result.component.css'
})

export class SkipperResultsComponent implements OnInit {
  userId!: string;
  results: ExamResultDetailsDTO[] = [];

  constructor(
    private route: ActivatedRoute,
    private skipperService: SkipperService
  ) {}

  ngOnInit() {
    this.userId = this.route.snapshot.paramMap.get('userId')!;
    this.skipperService.getExamResults(this.userId).subscribe((data) => {
    this.results = data;
    console.log(this.results);
    });
  }
}
