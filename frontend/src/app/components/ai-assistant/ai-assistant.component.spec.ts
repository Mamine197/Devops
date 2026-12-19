import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AiAssistantComponent } from './ai-assistant.component';
import { ApiService } from '../../services/api.service';

describe('AiAssistantComponent', () => {
  let fixture: ComponentFixture<AiAssistantComponent>;
  let component: AiAssistantComponent;

  beforeEach(async () => {
    const apiMock = {
      getProjects: jest.fn().mockReturnValue(of([{ id: 1, name: 'TeamPilot AI' }])),
      generateSummary: jest.fn().mockReturnValue(of({
        projectId: 1, generatedAt: '2026-12-19', highlights: ['Résumé test'], rawSummary: 'Résumé test', degraded: true, degradedMessage: 'Service IA indisponible'
      })),
      analyzeBlockers: jest.fn().mockReturnValue(of({
        projectId: 1, generatedAt: '2026-12-19', groups: [{ theme: 'Infra', count: 1, sources: ['Daily 19/12'] }], degraded: false, degradedMessage: null
      })),
      getRecommendations: jest.fn().mockReturnValue(of({
        projectId: 1, generatedAt: '2026-12-19', recommendations: [{ id: 'r1', text: 'Action 1', source: 'Tâche #1', actionType: 'REVIEW' }], degraded: false, degradedMessage: null
      }))
    };

    await TestBed.configureTestingModule({
      imports: [AiAssistantComponent],
      providers: [{ provide: ApiService, useValue: apiMock }]
    }).compileComponents();

    fixture = TestBed.createComponent(AiAssistantComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should display degraded message when AI is degraded', () => {
    expect(component.degradedMessage()).toContain('indisponible');
  });

  it('should allow accepting or dismissing recommendations', () => {
    component.acceptRec('r1');
    expect(component.acceptedIds()).toContain('r1');
  });
});
