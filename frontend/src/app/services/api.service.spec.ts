import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ApiService } from './api.service';

describe('ApiService', () => {
  let service: ApiService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(ApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should fetch projects', () => {
    service.getProjects().subscribe((projects) => {
      expect(projects.length).toBe(1);
      expect(projects[0].name).toBe('TeamPilot AI');
    });
    const req = httpMock.expectOne('/api/projects');
    expect(req.request.method).toBe('GET');
    req.flush([{ id: 1, name: 'TeamPilot AI' }]);
  });

  it('should update task status via PATCH', () => {
    service.updateTaskStatus(10, 'DONE').subscribe((t) => {
      expect(t.status).toBe('DONE');
    });
    const req = httpMock.expectOne('/api/tasks/10/status');
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ status: 'DONE' });
    req.flush({ id: 10, status: 'DONE' });
  });
});
