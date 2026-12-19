import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { KanbanComponent } from './kanban.component';
import { ApiService } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';

describe('KanbanComponent', () => {
  let fixture: ComponentFixture<KanbanComponent>;
  let component: KanbanComponent;
  let apiMock: { getProjects: jest.Mock; getTasks: jest.Mock; updateTaskStatus: jest.Mock };

  beforeEach(async () => {
    apiMock = {
      getProjects: jest.fn().mockReturnValue(of([{ id: 1, name: 'TeamPilot AI', members: [] }])),
      getTasks: jest.fn().mockReturnValue(of([
        { id: 10, title: 'T1', status: 'TODO', priority: 'HIGH', projectId: 1, assigneeId: 1, assigneeName: 'Jad', dueDate: '2026-12-20', description: '' },
        { id: 11, title: 'T2', status: 'DONE', priority: 'LOW', projectId: 1, assigneeId: 1, assigneeName: 'Jad', dueDate: '2026-12-18', description: '' }
      ])),
      updateTaskStatus: jest.fn().mockReturnValue(of({ id: 10, title: 'T1', status: 'IN_PROGRESS', priority: 'HIGH', projectId: 1 }))
    };

    await TestBed.configureTestingModule({
      imports: [KanbanComponent],
      providers: [
        provideRouter([]),
        { provide: ApiService, useValue: apiMock },
        { provide: AuthService, useValue: { hasRole: () => true } }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(KanbanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should filter tasks by status column', () => {
    expect(component.tasksByStatus('TODO').length).toBe(1);
    expect(component.tasksByStatus('DONE').length).toBe(1);
  });

  it('should update task status when changed', () => {
    const task = component.tasks()[0];
    component.changeStatus(task, 'IN_PROGRESS');
    expect(apiMock.updateTaskStatus).toHaveBeenCalledWith(10, 'IN_PROGRESS');
    expect(component.tasksByStatus('IN_PROGRESS').length).toBe(1);
  });
});
