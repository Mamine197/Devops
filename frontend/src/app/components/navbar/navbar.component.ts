import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar" *ngIf="auth.currentUser() as user">
      <div class="nav-inner">
        <div class="nav-left">
          <a routerLink="/projects" class="brand">TeamPilot AI</a>
          <div class="nav-links">
            <a routerLink="/projects" routerLinkActive="active">Projets</a>
            <a routerLink="/kanban" routerLinkActive="active">Kanban</a>
            <a routerLink="/daily" routerLinkActive="active">Daily</a>
            <a routerLink="/dashboard" routerLinkActive="active">Dashboard</a>
            <a *ngIf="auth.hasRole('ADMIN', 'PROJECT_MANAGER')" routerLink="/assistant" routerLinkActive="active">Assistant IA</a>
            <a *ngIf="auth.hasRole('ADMIN')" routerLink="/users" routerLinkActive="active">Utilisateurs</a>
          </div>
        </div>
        <div class="nav-right">
          <span class="user-info">{{ user.name }} · {{ roleLabel(user.role) }}</span>
          <button class="btn-logout" (click)="auth.logout()">Déconnexion</button>
        </div>
      </div>
    </nav>
  `,
  styles: [`
    .navbar {
      background: var(--nav-bg);
      color: #fff;
      padding: 0 24px;
      height: 58px;
      display: flex;
      align-items: center;
    }
    .nav-inner {
      width: 100%;
      max-width: 1200px;
      margin: 0 auto;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
    .nav-left { display: flex; align-items: center; gap: 28px; }
    .brand { font-weight: 800; font-size: 18px; color: #fff; text-decoration: none; }
    .nav-links { display: flex; gap: 16px; }
    .nav-links a {
      color: #cbd5e1;
      text-decoration: none;
      font-size: 14px;
      font-weight: 500;
      padding: 6px 10px;
      border-radius: 6px;
    }
    .nav-links a:hover, .nav-links a.active {
      color: #fff;
      background: rgba(255, 255, 255, 0.12);
    }
    .nav-right { display: flex; align-items: center; gap: 14px; font-size: 13px; color: #cbd5e1; }
    .btn-logout {
      background: transparent;
      border: 1px solid #475569;
      color: #e2e8f0;
      padding: 5px 12px;
      border-radius: 6px;
      cursor: pointer;
      font-size: 12px;
    }
    .btn-logout:hover { background: rgba(255,255,255,0.1); }
  `]
})
export class NavbarComponent {
  auth = inject(AuthService);

  roleLabel(role: string): string {
    if (role === 'ADMIN') return 'Administrateur';
    if (role === 'PROJECT_MANAGER') return 'Chef de projet';
    return 'Membre';
  }
}
