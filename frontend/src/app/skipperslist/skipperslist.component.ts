import { Component, OnInit } from '@angular/core';
import { SkippersListService } from './skipperslist.service';  // Adjust import path as necessary
import { SkipperDTO } from '../types';  // Adjust import path as necessary

@Component({
  selector: 'app-skipperslist',
  templateUrl: './skipperslist.component.html',
  styleUrls: ['./skipperslist.component.css']
})
export class SkippersListComponent implements OnInit {

  skippers: SkipperDTO[] = [];  // To store the list of skippers

  constructor(private skipperService: SkippersListService) {}

  ngOnInit(): void {
    this.fetchSkippers();  // Fetch skippers when component is initialized
  }

  // Method to fetch skippers from the backend
  fetchSkippers(): void {
    this.skipperService.getSkippers().subscribe(
      (data) => {
        this.skippers = data;
        console.log(this.skippers);
      },
      (error) => {
        console.error('Error fetching skippers:', error);
      }
    );
  }
}

