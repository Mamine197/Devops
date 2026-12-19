import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { Role, User } from '../../models/types';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-container">
      <div class="header-bar">
        <h1>Administration des utilisateurs</h1>
        <button class="btn btn-primary" (click)="showModal.set(true)">+ Nouvel utilisateur</button>
      </div>

      <div class="card">
        <table>
          <thead>
            <tr>
              <th>Nom</th>
              <th>E-mail</th>
              <th>Rôle</th>
              <th>Statut</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let u of users()">
              <td>{{ u.name }}</td>
              <td>{{ u.email }}</td>
              <td><span class="badge badge-blue">{{ u.role }}</span></td>
              <td>
                <span class="badge" [ngClass]="u.active ? 'badge-green' : 'badge-red'">
                  {{ u.active ? 'Actif' : 'Désactivé' }}
                </span>
              </td>
              <td>
                <button class="btn btn-secondary" (click)="toggleActive(u)">
                  {{ u.active ? 'Désactiver' : 'Activer' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="modal-backdrop" *ngIf="showModal()">
        <div class="modal card">
          <h2>Créer un compte</h2>
          <form (ngSubmit)="createUser()">
            <div class="form-group">
              <label>Nom complet</label>
              <input name="name" [(ngModel)]="newUser.name" required>
            </div>
            <div class="form-group">
              <label>E-mail</label>
              <input type="email" name="email" [(ngModel)]="newUser.email" required>
            </div>
            <div class="form-group">
              <label>Mot de passe</label>
              <input type="password" name="password" [(ngModel)]="newUser.password" required>
            </div>
            <div class="form-group">
              <label>Rôle</label>
              <select name="role" [(ngModel)]="newUser.role">
                <option value="MEMBER">Membre</option>
                <option value="PROJECT_MANAGER">Chef de projet</option>
                <option value="ADMIN">Administrateur</option>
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
    .header-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
    h1 { margin: 0; font-size: 22px; }
    table { width: 100%; border-collapse: collapse; font-size: 14px; }
    th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid var(--border); }
    .modal-backdrop {
      position: fixed; inset: 0; background: rgba(15,23,42,0.5);
      display: flex; align-items: center; justify-content: center; z-index: 50;
    }
    .modal { width: 100%; max-width: 420px; }
    .modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 14px; }
  `]
})
export class UsersComponent implements OnInit {
  private api = inject(ApiService);
  users = signal<User[]>([]);
  showModal = signal(false);

  newUser: { name: string; email: string; password: string; role: Role } = {
    name: '', email: '', password: '', role: 'MEMBER'
  };

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.api.getUsers().subscribe((list) => this.users.set(list));
  }

  createUser(): void {
    this.api.createUser(this.newUser).subscribe(() => {
      this.showModal.set(false);
      this.newUser = { name: '', email: '', password: '', role: 'MEMBER' };
      this.loadUsers();
    });
  }

  toggleActive(u: User): void {
    this.api.toggleUserActive(u.id, !u.active).subscribe(() => this.loadUsers());
  }
}
