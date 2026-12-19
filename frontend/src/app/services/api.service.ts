import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AiSummaryResponse,
  BlockerAnalysisResponse,
  DailyReport,
  DashboardData,
  Project,
  RecommendationsResponse,
  Task,
  TaskStatus,
  User
} from '../models/types';

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private http: HttpClient) {}

  // Users
  getUsers(): Observable<User[]> {
    return this.http.get<User[]>('/api/users');
  }
  getUserDirectory(): Observable<User[]> {
    return this.http.get<User[]>('/api/users/directory');
  }
  createUser(payload: Partial<User> & { password: string }): Observable<User> {
    return this.http.post<User>('/api/users', payload);
  }
  toggleUserActive(id: number, active: boolean): Observable<User> {
    return this.http.patch<User>(`/api/users/${id}/active?active=${active}`, {});
  }

  // Projects
  getProjects(): Observable<Project[]> {
    return this.http.get<Project[]>('/api/projects');
  }
  getProject(id: number): Observable<Project> {
    return this.http.get<Project>(`/api/projects/${id}`);
  }
  createProject(payload: Partial<Project>): Observable<Project> {
    return this.http.post<Project>('/api/projects', payload);
  }
  updateProject(id: number, payload: Partial<Project>): Observable<Project> {
    return this.http.put<Project>(`/api/projects/${id}`, payload);
  }
  addMember(projectId: number, userId: number): Observable<Project> {
    return this.http.post<Project>(`/api/projects/${projectId}/members/${userId}`, {});
  }
  removeMember(projectId: number, userId: number): Observable<Project> {
    return this.http.delete<Project>(`/api/projects/${projectId}/members/${userId}`);
  }

  // Tasks & Kanban
  getTasks(projectId: number): Observable<Task[]> {
    return this.http.get<Task[]>(`/api/projects/${projectId}/tasks`);
  }
  createTask(projectId: number, payload: Partial<Task>): Observable<Task> {
    return this.http.post<Task>(`/api/projects/${projectId}/tasks`, payload);
  }
  updateTaskStatus(taskId: number, status: TaskStatus): Observable<Task> {
    return this.http.patch<Task>(`/api/tasks/${taskId}/status`, { status });
  }

  // Daily Stand-up
  submitDaily(projectId: number, payload: {
    reportDate?: string;
    accomplished: string;
    planned: string;
    blockers: { description: string; linkedTaskId?: number | null }[];
  }): Observable<DailyReport> {
    return this.http.post<DailyReport>(`/api/projects/${projectId}/daily-reports`, payload);
  }
  getProjectDailies(projectId: number, date?: string): Observable<DailyReport[]> {
    const q = date ? `?date=${date}` : '';
    return this.http.get<DailyReport[]>(`/api/projects/${projectId}/daily-reports${q}`);
  }
  getMyDailies(): Observable<DailyReport[]> {
    return this.http.get<DailyReport[]>('/api/daily-reports/me');
  }

  // Dashboard
  getDashboard(projectId: number): Observable<DashboardData> {
    return this.http.get<DashboardData>(`/api/projects/${projectId}/dashboard`);
  }

  // AI Assistant
  generateSummary(projectId: number): Observable<AiSummaryResponse> {
    return this.http.post<AiSummaryResponse>(`/api/projects/${projectId}/ai/summary`, {});
  }
  analyzeBlockers(projectId: number): Observable<BlockerAnalysisResponse> {
    return this.http.post<BlockerAnalysisResponse>(`/api/projects/${projectId}/ai/blockers`, {});
  }
  getRecommendations(projectId: number): Observable<RecommendationsResponse> {
    return this.http.post<RecommendationsResponse>(`/api/projects/${projectId}/ai/recommendations`, {});
  }
}
