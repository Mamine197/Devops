import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { DashboardData, Project } from '../../models/types';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-container">
      <div class="header-bar">
        <h1>Dashboard — {{ data()?.projectName || 'Projet' }}</h1>
        <select [ngModel]="selectedProjectId()" (ngModelChange)="loadDashboard($event)" style="width: 240px;">
          <option *ngFor="let p of projects()" [ngValue]="p.id">{{ p.name }}</option>
        </select>
      </div>

      <ng-container *ngIf="data() as d">
        <div class="kpi-grid">
          <div class="card kpi"><span class="kpi-label">À faire</span><strong class="kpi-val">{{ d.todoCount }}</strong></div>
          <div class="card kpi"><span class="kpi-label">En cours</span><strong class="kpi-val blue">{{ d.inProgressCount }}</strong></div>
          <div class="card kpi"><span class="kpi-label">Terminée</span><strong class="kpi-val green">{{ d.doneCount }}</strong></div>
          <div class="card kpi"><span class="kpi-label">En retard</span><strong class="kpi-val red">{{ d.overdueCount }}</strong></div>
        </div>

        <div class="mid-grid">
          <div class="card">
            <h3>Tâches par statut</h3>
            <div class="bar-row"><span>À faire</span><div class="bar"><div class="fill gray" [style.width.%]="pct(d.todoCount, d.totalTasks)"></div></div><strong>{{ d.todoCount }}</strong></div>
            <div class="bar-row"><span>En cours</span><div class="bar"><div class="fill blue" [style.width.%]="pct(d.inProgressCount, d.totalTasks)"></div></div><strong>{{ d.inProgressCount }}</strong></div>
            <div class="bar-row"><span>Terminée</span><div class="bar"><div class="fill green" [style.width.%]="pct(d.doneCount, d.totalTasks)"></div></div><strong>{{ d.doneCount }}</strong></div>
            <div class="bar-row"><span>En retard</span><div class="bar"><div class="fill red" [style.width.%]="pct(d.overdueCount, d.totalTasks)"></div></div><strong>{{ d.overdueCount }}</strong></div>
          </div>

          <div class="card">
            <h3>Progression du projet</h3>
            <div class="progress-bar">
              <div class="progress-fill" [style.width.%]="d.progressPercent"></div>
            </div>
            <p class="muted">{{ d.doneCount }} / {{ d.totalTasks }} tâches terminées · {{ d.progressPercent }} %</p>

            <h3 style="margin-top: 20px;">Blocages déclarés ({{ d.openBlockers.length }})</h3>
            <ul class="simple-list">
              <li *ngFor="let b of d.openBlockers">{{ b.description }} <span class="muted">({{ b.authorName }})</span></li>
              <li *ngIf="d.openBlockers.length === 0" class="muted">Aucun blocage ouvert.</li>
            </ul>
          </div>
        </div>

        <div class="card" style="margin-top: 20px;">
          <h3>Tâches en retard</h3>
          <div class="overdue-row" *ngFor="let t of d.overdueTasks">
            <strong>{{ t.title }}</strong>
            <span>Resp. {{ t.assigneeName }}</span>
            <span class="red">Échéance : {{ t.dueDate }}</span>
          </div>
          <div *ngIf="d.overdueTasks.length === 0" class="muted">Aucune tâche en retard.</div>
        </div>
      </ng-container>
    </div>
  `,
  styles: [`
    .header-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
    h1 { margin: 0; font-size: 22px; }
    .kpi-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
    @media (max-width: 800px) { .kpi-grid { grid-template-columns: repeat(2, 1fr); } }
    .kpi { display: flex; flex-direction: column; gap: 6px; }
    .kpi-label { font-size: 13px; color: var(--muted); }
    .kpi-val { font-size: 28px; }
    .blue { color: var(--primary); }
    .green { color: var(--success); }
    .red { color: var(--danger); }
    .mid-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
    @media (max-width: 800px) { .mid-grid { grid-template-columns: 1fr; } }
    .bar-row { display: grid; grid-template-columns: 80px 1fr 30px; align-items: center; gap: 10px; margin-bottom: 10px; font-size: 13px; }
    .bar { height: 10px; background: #e2e8f0; border-radius: 999px; overflow: hidden; }
    .fill { height: 100%; }
    .fill.gray { background: #64748b; }
    .fill.blue { background: var(--primary); }
    .fill.green { background: var(--success); }
    .fill.red { background: var(--danger); }
    .progress-bar { height: 12px; background: #e2e8f0; border-radius: 999px; overflow: hidden; margin-bottom: 8px; }
    .progress-fill { height: 100%; background: var(--primary); }
    .muted { color: var(--muted); font-size: 13px; }
    .simple-list { padding-left: 18px; margin: 8px 0 0; font-size: 13px; }
    .overdue-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid var(--border); font-size: 13px; }
  `]
})
export class DashboardComponent implements OnInit {
  private api = inject(ApiService);
  projects = signal<Project[]>([]);
  selectedProjectId = signal<number | null>(null);
  data = signal<DashboardData | null>(null);

  ngOnInit(): void {
    this.api.getProjects().subscribe((list) => {
      this.projects.set(list);
      if (list.length > 0) {
        this.loadDashboard(list[0].id);
      }
    });
  }

  loadDashboard(projectId: number): void {
    this.selectedProjectId.set(projectId);
    this.api.getDashboard(projectId).subscribe((d) => this.data.set(d));
  }

  pct(part: number, total: number): number {
    return total === 0 ? 0 : Math.round((part * 100) / total);
  }
}
