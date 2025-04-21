import { Component, OnInit } from '@angular/core';
import { SkippersListService } from './skipperslist.service';  // Adjust import path as necessary
import { SkipperDTO } from '../types';  // Adjust import path as necessary

@Component({
  selector: 'app-skipperslist',
  templateUrl: './skipperslist.component.html',
  styleUrls: ['./skipperslist.component.css']
})
export class SkippersListComponent implements OnInit {

  skippers: SkipperDTO[] = [];
  skippersnum = 0;

  constructor(private skipperService: SkippersListService) {}

  ngOnInit(): void {
    this.fetchSkippers();
  }

  // Method to fetch skippers from the backend
  fetchSkippers(): void {
    this.skipperService.getAllSkipper().subscribe(
      (data) => {
        this.skippers = data;
        this.skippersnum = this.skippers.length;
        console.log(this.skippers);
        console.log(this.skippersnum);
      },
      (error) => {
        console.error('Error fetching skippers:', error);
      }
    );
  }
}
