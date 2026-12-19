export type Role = 'ADMIN' | 'PROJECT_MANAGER' | 'MEMBER';
export type ProjectStatus = 'ACTIVE' | 'COMPLETED' | 'ARCHIVED';
export type TaskPriority = 'HIGH' | 'MEDIUM' | 'LOW';
export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE';

export interface User {
  id: number;
  name: string;
  email: string;
  role: Role;
  active: boolean;
}

export interface LoginResponse {
  token: string;
  user: User;
}

export interface ProjectMember {
  id: number;
  name: string;
  email: string;
  role: string;
}

export interface Project {
  id: number;
  name: string;
  description: string;
  startDate: string;
  dueDate: string;
  status: ProjectStatus;
  managerId: number;
  managerName: string;
  memberCount: number;
  progressPercent: number;
  members: ProjectMember[];
}

export interface Task {
  id: number;
  title: string;
  description: string;
  projectId: number;
  assigneeId: number | null;
  assigneeName: string | null;
  priority: TaskPriority;
  dueDate: string;
  status: TaskStatus;
}

export interface Blocker {
  id: number;
  description: string;
  linkedTaskId: number | null;
  linkedTaskTitle: string | null;
  status: 'OPEN' | 'RESOLVED';
}

export interface DailyReport {
  id: number;
  projectId: number;
  projectName: string;
  authorId: number;
  authorName: string;
  reportDate: string;
  accomplished: string;
  planned: string;
  blockers: Blocker[];
}

export interface DashboardData {
  projectId: number;
  projectName: string;
  todoCount: number;
  inProgressCount: number;
  doneCount: number;
  overdueCount: number;
  totalTasks: number;
  progressPercent: number;
  overdueTasks: { id: number; title: string; assigneeName: string; dueDate: string; priority: TaskPriority }[];
  openBlockers: { id: number; description: string; authorName: string; reportDate: string }[];
}

export interface AiSummaryResponse {
  projectId: number;
  generatedAt: string;
  highlights: string[];
  rawSummary: string;
  degraded: boolean;
  degradedMessage: string | null;
}

export interface BlockerGroup {
  theme: string;
  count: number;
  sources: string[];
}

export interface BlockerAnalysisResponse {
  projectId: number;
  generatedAt: string;
  groups: BlockerGroup[];
  degraded: boolean;
  degradedMessage: string | null;
}

export interface Recommendation {
  id: string;
  text: string;
  source: string;
  actionType: string;
}

export interface RecommendationsResponse {
  projectId: number;
  generatedAt: string;
  recommendations: Recommendation[];
  degraded: boolean;
  degradedMessage: string | null;
}
