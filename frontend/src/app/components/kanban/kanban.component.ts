import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { Project, Task, TaskPriority, TaskStatus } from '../../models/types';

@Component({
  selector: 'app-kanban',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-container">
      <div class="header-bar">
        <div class="title-group">
          <h1>Kanban — {{ currentProject()?.name || 'Projet' }}</h1>
          <select [ngModel]="selectedProjectId()" (ngModelChange)="onProjectChange($event)" style="width: 240px;">
            <option *ngFor="let p of projects()" [ngValue]="p.id">{{ p.name }}</option>
          </select>
        </div>
        <button *ngIf="auth.hasRole('ADMIN', 'PROJECT_MANAGER')" class="btn btn-primary" (click)="showModal.set(true)">
          + Nouvelle tâche
        </button>
      </div>

      <div *ngIf="errorMsg()" class="alert-error" style="margin-bottom: 14px;">{{ errorMsg() }}</div>

      <div class="kanban-board">
        <div class="kanban-col" *ngFor="let col of columns">
          <div class="col-header">
            <span>{{ col.label }} ({{ tasksByStatus(col.status).length }})</span>
          </div>
          <div class="task-list">
            <div class="task-card" *ngFor="let t of tasksByStatus(col.status)">
              <div class="task-title">{{ t.title }}</div>
              <div class="task-meta">
                <span class="badge" [ngClass]="priorityClass(t.priority)">{{ priorityLabel(t.priority) }}</span>
                <span class="due">Échéance : {{ t.dueDate || '—' }}</span>
              </div>
              <div class="task-footer">
                <span class="assignee">{{ t.assigneeName || 'Non assigné' }}</span>
                <select [ngModel]="t.status" (ngModelChange)="changeStatus(t, $event)" class="status-select">
                  <option value="TODO">À faire</option>
                  <option value="IN_PROGRESS">En cours</option>
                  <option value="DONE">Terminée</option>
                </select>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Nouvelle Tâche -->
      <div class="modal-backdrop" *ngIf="showModal()">
        <div class="modal card">
          <h2>Créer une tâche</h2>
          <form (ngSubmit)="createTask()">
            <div class="form-group">
              <label>Titre</label>
              <input name="title" [(ngModel)]="newTask.title" required>
            </div>
            <div class="form-group">
              <label>Description</label>
              <textarea name="desc" rows="2" [(ngModel)]="newTask.description"></textarea>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>Priorité</label>
                <select name="priority" [(ngModel)]="newTask.priority">
                  <option value="HIGH">Haute</option>
                  <option value="MEDIUM">Moyenne</option>
                  <option value="LOW">Basse</option>
                </select>
              </div>
              <div class="form-group">
                <label>Échéance</label>
                <input type="date" name="dueDate" [(ngModel)]="newTask.dueDate">
              </div>
            </div>
            <div class="form-group">
              <label>Responsable</label>
              <select name="assignee" [(ngModel)]="newTask.assigneeId">
                <option [ngValue]="null">Non assigné</option>
                <option *ngFor="let m of currentProject()?.members || []" [ngValue]="m.id">{{ m.name }}</option>
              </select>
            </div>
            <div class="modal-actions">
              <button type="button" class="btn btn-secondary" (click)="showModal.set(false)">Annuler</button>
              <button type="submit" class="btn btn-primary">Créer</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .header-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; flex-wrap: wrap; gap: 12px; }
    .title-group { display: flex; align-items: center; gap: 16px; }
    h1 { margin: 0; font-size: 22px; }
    .kanban-board { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
    @media (max-width: 900px) { .kanban-board { grid-template-columns: 1fr; } }
    .kanban-col {
      background: #e2e8f0;
      border-radius: 10px;
      padding: 14px;
      min-height: 460px;
    }
    .col-header { font-weight: 700; font-size: 15px; margin-bottom: 12px; color: #1e293b; }
    .task-list { display: flex; flex-direction: column; gap: 12px; }
    .task-card {
      background: #fff;
      border-radius: 8px;
      padding: 14px;
      border: 1px solid var(--border);
      box-shadow: 0 1px 2px rgba(0,0,0,0.04);
    }
    .task-title { font-weight: 600; font-size: 14px; margin-bottom: 10px; }
    .task-meta { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; font-size: 12px; color: var(--muted); }
    .task-footer { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
    .assignee { font-size: 12px; font-weight: 600; color: #334155; }
    .status-select { width: auto; padding: 4px 8px; font-size: 12px; }
    .modal-backdrop {
      position: fixed; inset: 0; background: rgba(15,23,42,0.5);
      display: flex; align-items: center; justify-content: center; z-index: 50;
    }
    .modal { width: 100%; max-width: 460px; }
    .form-row { display: flex; gap: 12px; }
    .form-row > * { flex: 1; }
    .modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 14px; }
  `]
})
export class KanbanComponent implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);
  auth = inject(AuthService);

  projects = signal<Project[]>([]);
  selectedProjectId = signal<number | null>(null);
  tasks = signal<Task[]>([]);
  showModal = signal(false);
  errorMsg = signal<string | null>(null);

  currentProject = computed(() => this.projects().find((p) => p.id === this.selectedProjectId()) || null);

  columns: { label: string; status: TaskStatus }[] = [
    { label: 'À faire', status: 'TODO' },
    { label: 'En cours', status: 'IN_PROGRESS' },
    { label: 'Terminée', status: 'DONE' }
  ];

  newTask: { title: string; description: string; priority: TaskPriority; dueDate: string; assigneeId: number | null } = {
    title: '', description: '', priority: 'MEDIUM', dueDate: '', assigneeId: null
  };

  ngOnInit(): void {
    const queryPid = Number(this.route.snapshot.queryParamMap.get('projectId'));
    this.api.getProjects().subscribe((list) => {
      this.projects.set(list);
      if (list.length > 0) {
        const pid = queryPid && list.some((p) => p.id === queryPid) ? queryPid : list[0].id;
        this.onProjectChange(pid);
      }
    });
  }

  onProjectChange(projectId: number): void {
    this.selectedProjectId.set(projectId);
    this.loadTasks(projectId);
  }

  loadTasks(projectId: number): void {
    this.api.getTasks(projectId).subscribe((t) => this.tasks.set(t));
  }

  tasksByStatus(status: TaskStatus): Task[] {
    return this.tasks().filter((t) => t.status === status);
  }

  changeStatus(task: Task, newStatus: TaskStatus): void {
    this.errorMsg.set(null);
    this.api.updateTaskStatus(task.id, newStatus).subscribe({
      next: (updated) => {
        this.tasks.update((list) => list.map((item) => (item.id === updated.id ? updated : item)));
      },
      error: () => {
        this.errorMsg.set('Action refusée : seul le responsable ou le chef de projet peut modifier le statut.');
        const pid = this.selectedProjectId();
        if (pid) this.loadTasks(pid);
      }
    });
  }

  createTask(): void {
    const pid = this.selectedProjectId();
    if (!pid || !this.newTask.title.trim()) return;
    this.api.createTask(pid, {
      title: this.newTask.title,
      description: this.newTask.description,
      priority: this.newTask.priority,
      dueDate: this.newTask.dueDate || undefined,
      assigneeId: this.newTask.assigneeId,
      status: 'TODO'
    }).subscribe(() => {
      this.showModal.set(false);
      this.newTask = { title: '', description: '', priority: 'MEDIUM', dueDate: '', assigneeId: null };
      this.loadTasks(pid);
    });
  }

  priorityClass(p: TaskPriority): string {
    if (p === 'HIGH') return 'badge-red';
    if (p === 'MEDIUM') return 'badge-amber';
    return 'badge-green';
  }

  priorityLabel(p: TaskPriority): string {
    if (p === 'HIGH') return 'Haute';
    if (p === 'MEDIUM') return 'Moyenne';
    return 'Basse';
  }
}
