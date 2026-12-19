import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Project, ProjectStatus, User } from '../../models/types';

@Component({
  selector: 'app-projects',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-container">
      <div class="page-header">
        <h1>Mes projets</h1>
        <button *ngIf="auth.hasRole('ADMIN', 'PROJECT_MANAGER')" class="btn btn-primary" (click)="openCreate()">
          + Nouveau projet
        </button>
      </div>

      <div class="projects-grid">
        <div class="card project-card" *ngFor="let p of projects()">
          <div class="card-top">
            <h3>{{ p.name }}</h3>
            <span class="badge" [ngClass]="statusBadge(p.status)">{{ statusLabel(p.status) }}</span>
          </div>
          <p class="desc">{{ p.description || 'Aucune description' }}</p>
          <div class="meta">
            <div>Échéance : <strong>{{ p.dueDate || 'Non définie' }}</strong></div>
            <div>Membres : <strong>{{ p.memberCount }}</strong></div>
          </div>
          <div class="progress-row">
            <span>Progression</span>
            <strong>{{ p.progressPercent }} %</strong>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" [style.width.%]="p.progressPercent"
                 [class.done]="p.status === 'COMPLETED'"></div>
          </div>
          <div class="card-actions">
            <button class="btn btn-primary" (click)="openKanban(p.id)">Ouvrir</button>
            <button *ngIf="auth.hasRole('ADMIN', 'PROJECT_MANAGER')" class="btn btn-secondary" (click)="openMembers(p)">
              Membres
            </button>
          </div>
        </div>
      </div>

      <!-- Modal Création Projet -->
      <div class="modal-backdrop" *ngIf="showCreateModal()">
        <div class="modal card">
          <h2>Nouveau projet</h2>
          <form (ngSubmit)="createProject()">
            <div class="form-group">
              <label>Nom du projet</label>
              <input name="name" [(ngModel)]="newProject.name" required>
            </div>
            <div class="form-group">
              <label>Description</label>
              <textarea name="desc" rows="3" [(ngModel)]="newProject.description"></textarea>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>Date de début</label>
                <input type="date" name="startDate" [(ngModel)]="newProject.startDate">
              </div>
              <div class="form-group">
                <label>Échéance</label>
                <input type="date" name="dueDate" [(ngModel)]="newProject.dueDate">
              </div>
            </div>
            <div class="modal-actions">
              <button type="button" class="btn btn-secondary" (click)="showCreateModal.set(false)">Annuler</button>
              <button type="submit" class="btn btn-primary">Créer</button>
            </div>
          </form>
        </div>
      </div>

      <!-- Modal Gestion Membres -->
      <div class="modal-backdrop" *ngIf="selectedProject() as proj">
        <div class="modal card">
          <h2>Membres — {{ proj.name }}</h2>
          <ul class="member-list">
            <li *ngFor="let m of proj.members">
              <span>{{ m.name }} ({{ m.email }})</span>
              <button *ngIf="m.id !== proj.managerId" class="btn btn-secondary" (click)="removeMember(proj.id, m.id)">
                Retirer
              </button>
            </li>
          </ul>
          <div class="form-row" style="margin-top: 14px;">
            <select [(ngModel)]="selectedUserId">
              <option [ngValue]="null">Sélectionner un utilisateur...</option>
              <option *ngFor="let u of directory()" [ngValue]="u.id">{{ u.name }} ({{ u.role }})</option>
            </select>
            <button class="btn btn-primary" (click)="addMember(proj.id)">Ajouter</button>
          </div>
          <div class="modal-actions">
            <button class="btn btn-secondary" (click)="selectedProject.set(null)">Fermer</button>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
    h1 { margin: 0; font-size: 24px; }
    .projects-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 20px; }
    .card-top { display: flex; justify-content: space-between; align-items: center; gap: 10px; }
    .card-top h3 { margin: 0; font-size: 18px; }
    .desc { color: var(--muted); font-size: 13px; margin: 10px 0 14px; min-height: 36px; }
    .meta { font-size: 13px; color: #334155; display: flex; flex-direction: column; gap: 4px; margin-bottom: 14px; }
    .progress-row { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 6px; }
    .progress-bar { height: 8px; background: #e2e8f0; border-radius: 999px; overflow: hidden; margin-bottom: 16px; }
    .progress-fill { height: 100%; background: var(--primary); transition: width 0.3s; }
    .progress-fill.done { background: var(--success); }
    .card-actions { display: flex; gap: 10px; }
    .modal-backdrop {
      position: fixed; inset: 0; background: rgba(15,23,42,0.5);
      display: flex; align-items: center; justify-content: center; z-index: 50;
    }
    .modal { width: 100%; max-width: 480px; }
    .form-row { display: flex; gap: 12px; }
    .form-row > * { flex: 1; }
    .modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 18px; }
    .member-list { list-style: none; padding: 0; margin: 0; }
    .member-list li {
      display: flex; justify-content: space-between; align-items: center;
      padding: 8px 0; border-bottom: 1px solid var(--border); font-size: 14px;
    }
  `]
})
export class ProjectsComponent implements OnInit {
  private api = inject(ApiService);
  private router = inject(Router);
  auth = inject(AuthService);

  projects = signal<Project[]>([]);
  directory = signal<User[]>([]);
  showCreateModal = signal(false);
  selectedProject = signal<Project | null>(null);
  selectedUserId: number | null = null;

  newProject = { name: '', description: '', startDate: '', dueDate: '' };

  ngOnInit(): void {
    this.loadProjects();
  }

  loadProjects(): void {
    this.api.getProjects().subscribe((list) => this.projects.set(list));
  }

  openCreate(): void {
    this.newProject = { name: '', description: '', startDate: '', dueDate: '' };
    this.showCreateModal.set(true);
  }

  createProject(): void {
    if (!this.newProject.name.trim()) return;
    this.api.createProject({
      name: this.newProject.name,
      description: this.newProject.description,
      startDate: this.newProject.startDate || undefined,
      dueDate: this.newProject.dueDate || undefined,
      status: 'ACTIVE'
    }).subscribe(() => {
      this.showCreateModal.set(false);
      this.loadProjects();
    });
  }

  openMembers(p: Project): void {
    this.selectedProject.set(p);
    this.api.getUserDirectory().subscribe((users) => this.directory.set(users));
  }

  addMember(projectId: number): void {
    if (!this.selectedUserId) return;
    this.api.addMember(projectId, this.selectedUserId).subscribe((updated) => {
      this.selectedProject.set(updated);
      this.loadProjects();
    });
  }

  removeMember(projectId: number, userId: number): void {
    this.api.removeMember(projectId, userId).subscribe((updated) => {
      this.selectedProject.set(updated);
      this.loadProjects();
    });
  }

  openKanban(projectId: number): void {
    this.router.navigate(['/kanban'], { queryParams: { projectId } });
  }

  statusBadge(status: ProjectStatus): string {
    if (status === 'COMPLETED') return 'badge-green';
    if (status === 'ARCHIVED') return 'badge-gray';
    return 'badge-blue';
  }

  statusLabel(status: ProjectStatus): string {
    if (status === 'COMPLETED') return 'Clôturé';
    if (status === 'ARCHIVED') return 'Archivé';
    return 'En cours';
  }
}
