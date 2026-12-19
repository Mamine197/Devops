import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { DailyReport, Project, Task } from '../../models/types';

@Component({
  selector: 'app-daily',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-container">
      <h1>Daily Stand-up</h1>
      <div class="daily-grid">
        <div class="card">
          <form (ngSubmit)="submitDaily()">
            <div class="form-row">
              <div class="form-group">
                <label>Projet</label>
                <select name="projectId" [(ngModel)]="selectedProjectId" (ngModelChange)="onProjectChange($event)">
                  <option *ngFor="let p of projects()" [ngValue]="p.id">{{ p.name }}</option>
                </select>
              </div>
              <div class="form-group">
                <label>Date</label>
                <input type="date" name="reportDate" [(ngModel)]="reportDate">
              </div>
            </div>
            <div class="form-group">
              <label>Réalisé hier</label>
              <textarea name="accomplished" rows="3" [(ngModel)]="accomplished" placeholder="Ce que j'ai terminé..." required></textarea>
            </div>
            <div class="form-group">
              <label>Prévu aujourd'hui</label>
              <textarea name="planned" rows="3" [(ngModel)]="planned" placeholder="Ce que je prévois de faire..." required></textarea>
            </div>

            <div class="form-group">
              <label>Blocages</label>
              <div *ngFor="let b of blockers; let i = index" class="blocker-row">
                <input [name]="'bdesc' + i" [(ngModel)]="b.description" placeholder="Description du blocage...">
                <select [name]="'btask' + i" [(ngModel)]="b.linkedTaskId" style="max-width: 190px;">
                  <option [ngValue]="null">Tâche liée (opt.)</option>
                  <option *ngFor="let t of tasks()" [ngValue]="t.id">{{ t.title }}</option>
                </select>
              </div>
              <button type="button" class="btn btn-secondary" style="margin-top: 8px;" (click)="addBlockerRow()">
                + Ajouter un blocage
              </button>
            </div>

            <div *ngIf="feedback()" class="badge badge-green" style="margin-bottom: 10px;">{{ feedback() }}</div>
            <div style="text-align: right;">
              <button type="submit" class="btn btn-primary">Envoyer le compte rendu</button>
            </div>
          </form>
        </div>

        <div class="card">
          <h3>{{ auth.hasRole('ADMIN', 'PROJECT_MANAGER') ? 'Comptes rendus du projet' : 'Mes derniers comptes rendus' }}</h3>
          <div *ngIf="auth.hasRole('ADMIN', 'PROJECT_MANAGER')" class="form-group">
            <label>Filtrer par date</label>
            <input type="date" [(ngModel)]="filterDate" (ngModelChange)="loadReports()">
          </div>
          <div class="report-list">
            <div class="report-item" *ngFor="let r of reports()">
              <div class="report-head">
                <strong>{{ r.reportDate }}</strong> · {{ r.authorName }}
                <span class="badge" [ngClass]="r.blockers.length > 0 ? 'badge-red' : 'badge-green'">
                  {{ r.blockers.length > 0 ? r.blockers.length + ' blocage(s)' : 'aucun blocage' }}
                </span>
              </div>
              <div class="report-body">
                <div><strong>Réalisé :</strong> {{ r.accomplished }}</div>
                <div><strong>Prévu :</strong> {{ r.planned }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    h1 { margin: 0 0 20px; font-size: 24px; }
    .daily-grid { display: grid; grid-template-columns: 1.4fr 1fr; gap: 20px; }
    @media (max-width: 900px) { .daily-grid { grid-template-columns: 1fr; } }
    .form-row { display: flex; gap: 12px; }
    .form-row > * { flex: 1; }
    .blocker-row { display: flex; gap: 8px; margin-bottom: 8px; }
    .report-list { display: flex; flex-direction: column; gap: 12px; max-height: 460px; overflow-y: auto; }
    .report-item { padding: 12px; background: #f8fafc; border: 1px solid var(--border); border-radius: 8px; font-size: 13px; }
    .report-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
    .report-body { color: #334155; display: flex; flex-direction: column; gap: 3px; }
  `]
})
export class DailyComponent implements OnInit {
  private api = inject(ApiService);
  auth = inject(AuthService);

  projects = signal<Project[]>([]);
  tasks = signal<Task[]>([]);
  reports = signal<DailyReport[]>([]);
  feedback = signal<string | null>(null);

  selectedProjectId = 1;
  reportDate = new Date().toISOString().slice(0, 10);
  filterDate = '';
  accomplished = '';
  planned = '';
  blockers: { description: string; linkedTaskId: number | null }[] = [{ description: '', linkedTaskId: null }];

  ngOnInit(): void {
    this.api.getProjects().subscribe((list) => {
      this.projects.set(list);
      if (list.length > 0) {
        this.selectedProjectId = list[0].id;
        this.onProjectChange(list[0].id);
      }
    });
  }

  onProjectChange(projectId: number): void {
    this.api.getTasks(projectId).subscribe((t) => this.tasks.set(t));
    this.loadReports();
  }

  loadReports(): void {
    if (this.auth.hasRole('ADMIN', 'PROJECT_MANAGER')) {
      this.api.getProjectDailies(this.selectedProjectId, this.filterDate || undefined)
        .subscribe((r) => this.reports.set(r));
    } else {
      this.api.getMyDailies().subscribe((r) => this.reports.set(r));
    }
  }

  addBlockerRow(): void {
    this.blockers.push({ description: '', linkedTaskId: null });
  }

  submitDaily(): void {
    if (!this.accomplished.trim() || !this.planned.trim()) return;
    const validBlockers = this.blockers.filter((b) => b.description.trim().length > 0);
    this.api.submitDaily(this.selectedProjectId, {
      reportDate: this.reportDate,
      accomplished: this.accomplished,
      planned: this.planned,
      blockers: validBlockers
    }).subscribe(() => {
      this.accomplished = '';
      this.planned = '';
      this.blockers = [{ description: '', linkedTaskId: null }];
      this.feedback.set('Compte rendu enregistré avec succès.');
      this.loadReports();
    });
  }
}
