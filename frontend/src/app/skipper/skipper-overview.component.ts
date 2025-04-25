import { Component, OnInit } from '@angular/core';
import { SkipperService } from './skipper.service';
import { SkipperDTO } from '../types';

@Component({
  selector: 'app-skipper',
  templateUrl: './skipper-overview.component.html',
  styleUrl: './skipper-overview.component.css'
})
export class SkipperComponent implements OnInit{
  
  skippers: SkipperDTO[] = [];
  
  constructor(private skipperService: SkipperService) {}
  
  ngOnInit(): void {
    this.fetchSkippers();
  }
  
  fetchSkippers(): void {
    this.skipperService.getAllSkipper().subscribe(
      (data) => {
        this.skippers = data;
        this.skippers.forEach(element => {
          console.log(element.firstname);
        });
        console.log("==============\n"+this.skippers[2].role);
      },
      (error) => {
        console.error('Error fetching skippers:', error);
      }
    );
  }
}