import { TestBed } from '@angular/core/testing';

import { SkippersListService } from './skipperslist/skipperslist.service';

describe('SkipperslistService', () => {
  let service: SkippersListService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SkippersListService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
