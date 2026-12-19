import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="login-wrapper">
      <div class="login-card card">
        <div class="logo-box">TP</div>
        <h1>TeamPilot AI</h1>
        <p class="subtitle">Connectez-vous à votre espace</p>

        <form (ngSubmit)="onSubmit()">
          <div class="form-group">
            <label for="email">E-mail</label>
            <input id="email" name="email" type="email" [(ngModel)]="email" placeholder="prenom.nom@entreprise.com" required>
          </div>
          <div class="form-group">
            <label for="password">Mot de passe</label>
            <input id="password" name="password" type="password" [(ngModel)]="password" placeholder="••••••••" required>
          </div>

          <div *ngIf="error()" class="alert-error" style="margin-bottom: 14px;">
            {{ error() }}
          </div>

          <button type="submit" class="btn btn-primary full-width" [disabled]="loading()">
            {{ loading() ? 'Connexion en cours...' : 'Se connecter' }}
          </button>
        </form>

        <div class="demo-hint">
          Comptes démo : <code>sarah&#64;teampilot.ai</code> / <code>Chef123!</code> · <code>jad&#64;teampilot.ai</code> / <code>Member123!</code>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .login-wrapper {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 20px;
    }
    .login-card { width: 100%; max-width: 400px; text-align: center; padding: 32px 28px; }
    .logo-box {
      width: 52px; height: 52px; margin: 0 auto 12px;
      background: var(--primary); color: #fff;
      border-radius: 12px; display: flex; align-items: center; justify-content: center;
      font-weight: 800; font-size: 20px;
    }
    h1 { margin: 0; font-size: 22px; }
    .subtitle { color: var(--muted); font-size: 14px; margin: 6px 0 22px; }
    form { text-align: left; }
    .full-width { width: 100%; padding: 11px; }
    .demo-hint { margin-top: 18px; font-size: 12px; color: var(--muted); }
  `]
})
export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);

  email = '';
  password = '';
  loading = signal(false);
  error = signal<string | null>(null);

  onSubmit(): void {
    if (!this.email || !this.password) {
      this.error.set('Veuillez renseigner votre e-mail et votre mot de passe.');
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.auth.login(this.email, this.password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/projects']);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Identifiants invalides. Veuillez réessayer.');
      }
    });
  }
}
