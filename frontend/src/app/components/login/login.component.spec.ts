import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { LoginComponent } from './login.component';
import { AuthService } from '../../services/auth.service';

describe('LoginComponent', () => {
  let fixture: ComponentFixture<LoginComponent>;
  let component: LoginComponent;
  let authMock: { login: jest.Mock };
  let router: Router;

  beforeEach(async () => {
    authMock = { login: jest.fn() };
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authMock }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
  });

  it('should show error on empty submit', () => {
    component.onSubmit();
    expect(component.error()).toContain('renseigner');
    expect(authMock.login).not.toHaveBeenCalled();
  });

  it('should navigate to /projects on valid login', () => {
    const navSpy = jest.spyOn(router, 'navigate').mockResolvedValue(true);
    authMock.login.mockReturnValue(of({ token: 't', user: { id: 1 } }));
    component.email = 'sarah@teampilot.ai';
    component.password = 'Chef123!';
    component.onSubmit();
    expect(navSpy).toHaveBeenCalledWith(['/projects']);
  });

  it('should display error on invalid credentials', () => {
    authMock.login.mockReturnValue(throwError(() => new Error('401')));
    component.email = 'sarah@teampilot.ai';
    component.password = 'bad';
    component.onSubmit();
    expect(component.error()).toContain('Identifiants invalides');
  });
});
