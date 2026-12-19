import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import {
  AiSummaryResponse,
  BlockerAnalysisResponse,
  Project,
  RecommendationsResponse
} from '../../models/types';

@Component({
  selector: 'app-ai-assistant',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-container">
      <div class="header-bar">
        <h1>Assistant IA — {{ selectedProjectName() }}</h1>
        <select [ngModel]="selectedProjectId()" (ngModelChange)="onProjectChange($event)" style="width: 240px;">
          <option *ngFor="let p of projects()" [ngValue]="p.id">{{ p.name }}</option>
        </select>
      </div>

      <div class="alert-warning" style="margin-bottom: 18px;">
        <strong>Suggestions vérifiables</strong> — aucune modification n'est appliquée automatiquement sans votre validation.
      </div>

      <div *ngIf="degradedMessage()" class="alert-error" style="margin-bottom: 18px;">
        {{ degradedMessage() }}
      </div>

      <div class="ai-grid">
        <div class="card">
          <h3>Résumé des Daily</h3>
          <ul *ngIf="summary() as s" class="bullet-list">
            <li *ngFor="let h of s.highlights">{{ h }}</li>
          </ul>
          <button class="btn btn-secondary" (click)="refreshSummary()">Régénérer</button>
        </div>

        <div class="card">
          <h3>Groupes de blocages</h3>
          <div *ngIf="blockers() as b">
            <div class="group-item" *ngFor="let g of b.groups">
              <div class="group-head">
                <strong>{{ g.theme }}</strong>
                <span class="badge badge-blue">{{ g.count }} blocage(s)</span>
              </div>
              <div class="sources" *ngFor="let src of g.sources">{{ src }}</div>
            </div>
            <p *ngIf="b.groups.length === 0" class="muted">Aucun blocage ouvert détecté.</p>
          </div>
        </div>
      </div>

      <div class="card" style="margin-top: 20px;">
        <h3>Suggestions de suivi</h3>
        <div *ngIf="recommendations() as recRes">
          <div class="rec-row" *ngFor="let r of recRes.recommendations">
            <div>
              <strong>{{ r.text }}</strong>
              <div class="sources">{{ r.source }}</div>
            </div>
            <div class="rec-actions" *ngIf="!dismissedIds().includes(r.id) && !acceptedIds().includes(r.id)">
              <button class="btn btn-success" (click)="acceptRec(r.id)">Valider</button>
              <button class="btn btn-secondary" (click)="dismissRec(r.id)">Ignorer</button>
            </div>
            <span *ngIf="acceptedIds().includes(r.id)" class="badge badge-green">Validée</span>
            <span *ngIf="dismissedIds().includes(r.id)" class="badge badge-gray">Ignorée</span>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .header-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
    h1 { margin: 0; font-size: 22px; }
    .ai-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
    @media (max-width: 850px) { .ai-grid { grid-template-columns: 1fr; } }
    .bullet-list { padding-left: 18px; font-size: 14px; display: flex; flex-direction: column; gap: 8px; }
    .group-item { padding: 10px; background: #f8fafc; border: 1px solid var(--border); border-radius: 8px; margin-bottom: 10px; }
    .group-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
    .sources { font-size: 12px; color: var(--primary); margin-top: 3px; }
    .rec-row { display: flex; justify-content: space-between; align-items: center; gap: 12px; padding: 12px 0; border-bottom: 1px solid var(--border); }
    .rec-actions { display: flex; gap: 8px; }
    .muted { color: var(--muted); font-size: 13px; }
  `]
})
export class AiAssistantComponent implements OnInit {
  private api = inject(ApiService);

  projects = signal<Project[]>([]);
  selectedProjectId = signal<number | null>(null);
  summary = signal<AiSummaryResponse | null>(null);
  blockers = signal<BlockerAnalysisResponse | null>(null);
  recommendations = signal<RecommendationsResponse | null>(null);
  degradedMessage = signal<string | null>(null);
  acceptedIds = signal<string[]>([]);
  dismissedIds = signal<string[]>([]);

  ngOnInit(): void {
    this.api.getProjects().subscribe((list) => {
      this.projects.set(list);
      if (list.length > 0) {
        this.onProjectChange(list[0].id);
      }
    });
  }

  selectedProjectName(): string {
    return this.projects().find((p) => p.id === this.selectedProjectId())?.name || 'Projet';
  }

  onProjectChange(projectId: number): void {
    this.selectedProjectId.set(projectId);
    this.refreshSummary();
    this.api.analyzeBlockers(projectId).subscribe((res) => {
      this.blockers.set(res);
      if (res.degraded && res.degradedMessage) this.degradedMessage.set(res.degradedMessage);
    });
    this.api.getRecommendations(projectId).subscribe((res) => {
      this.recommendations.set(res);
    });
  }

  refreshSummary(): void {
    const pid = this.selectedProjectId();
    if (!pid) return;
    this.api.generateSummary(pid).subscribe({
      next: (res) => {
        this.summary.set(res);
        this.degradedMessage.set(res.degraded ? res.degradedMessage : null);
      },
      error: () => {
        this.degradedMessage.set("Le service d'IA est indisponible. L'application reste utilisable.");
      }
    });
  }

  acceptRec(id: string): void {
    this.acceptedIds.update((arr) => [...arr, id]);
  }

  dismissRec(id: string): void {
    this.dismissedIds.update((arr) => [...arr, id]);
  }
}
