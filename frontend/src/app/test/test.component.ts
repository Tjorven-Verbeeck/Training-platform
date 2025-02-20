import { Component, OnInit } from '@angular/core';
import { TestService } from '../test.service';
import {FormsModule} from '@angular/forms';

@Component({
  standalone: true,
  selector: 'app-test',
  imports: [FormsModule],
  templateUrl: './test.component.html',
  styleUrls: ['./test.component.css']
})
export class TestComponent implements OnInit {
  messages: any[] = [];
  newMessage: string = '';
  // banner
  newImage: string = '';

  constructor(private testService: TestService) {}

  async ngOnInit(): Promise<void> {
    this.loadMessages()
  }

  async loadMessages(): Promise<void> {
    try {
      this.messages = await this.testService.getTestData()
    } catch (error) {
      console.error('Error fetching messages:', error)
    }
  }

  async saveMessage(): Promise<void> {
    if (this.newMessage.trim()) {
      try {
        await this.testService.saveMessage(this.newMessage)
        this.newMessage = ""
        await this.loadMessages()
      } catch (error) {
        console.error('Error saving message', error)
      }
    }
  }

  // banner
  async saveImage(): Promise<void> {
    if (this.newImage.trim()) {
      try {
        await this.testService.saveImage(this.newImage)
        this.newImage = ""
      } catch (error) {
        console.error('Error saving image', error)
      }
    }
  }
}