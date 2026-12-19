import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, Router } from '@angular/router';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  afterEach(() => httpMock.verify());

  it('should store token and user on login', () => {
    service.login('sarah@teampilot.ai', 'Chef123!').subscribe((res) => {
      expect(res.token).toBe('jwt-123');
      expect(service.isAuthenticated()).toBe(true);
      expect(service.hasRole('PROJECT_MANAGER')).toBe(true);
    });

    const req = httpMock.expectOne('/api/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush({
      token: 'jwt-123',
      user: { id: 2, name: 'Sarah', email: 'sarah@teampilot.ai', role: 'PROJECT_MANAGER', active: true }
    });
  });

  it('should clear storage on logout', () => {
    const navSpy = jest.spyOn(router, 'navigate').mockResolvedValue(true);
    localStorage.setItem('teampilot_token', 'abc');
    service.logout();
    expect(service.isAuthenticated()).toBe(false);
    expect(navSpy).toHaveBeenCalledWith(['/login']);
  });
});
