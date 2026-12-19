package com.teampilot.service;

import com.teampilot.dto.TaskDtos.TaskRequest;
import com.teampilot.dto.TaskDtos.TaskResponse;
import com.teampilot.dto.TaskDtos.TaskStatusRequest;
import com.teampilot.exception.ForbiddenException;
import com.teampilot.exception.ResourceNotFoundException;
import com.teampilot.model.*;
import com.teampilot.repository.TaskRepository;
import com.teampilot.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectService projectService;
    private final Counter taskCreatedCounter;
    private final Counter taskStatusUpdatedCounter;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            ProjectService projectService,
            MeterRegistry meterRegistry) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectService = projectService;
        this.taskCreatedCounter = meterRegistry.counter("teampilot.tasks.created");
        this.taskStatusUpdatedCounter = meterRegistry.counter("teampilot.tasks.status.updated");
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listTasks(Long projectId, String userEmail) {
        projectService.getProjectAndVerifyAccess(projectId, userEmail);
        return taskRepository.findByProjectId(projectId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TaskResponse createTask(Long projectId, TaskRequest request, String userEmail) {
        Project project = projectService.getProjectAndVerifyManagerOrAdmin(projectId, userEmail);
        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setProject(project);
        task.setPriority(request.priority() != null ? request.priority() : TaskPriority.MEDIUM);
        task.setDueDate(request.dueDate());
        task.setStatus(request.status() != null ? request.status() : TaskStatus.TODO);
        if (request.assigneeId() != null) {
            User assignee = userRepository.findById(request.assigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found: " + request.assigneeId()));
            task.setAssignee(assignee);
        }
        Task saved = taskRepository.save(task);
        taskCreatedCounter.increment();
        return toResponse(saved);
    }

    @Transactional
    public TaskResponse updateTask(Long taskId, TaskRequest request, String userEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        projectService.getProjectAndVerifyManagerOrAdmin(task.getProject().getId(), userEmail);

        task.setTitle(request.title());
        task.setDescription(request.description());
        if (request.priority() != null) task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        if (request.status() != null) task.setStatus(request.status());
        if (request.assigneeId() != null) {
            User assignee = userRepository.findById(request.assigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found: " + request.assigneeId()));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }
        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, TaskStatusRequest request, String userEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        User currentUser = projectService.getUserByEmail(userEmail);
        Project project = projectService.getProjectAndVerifyAccess(task.getProject().getId(), userEmail);

        boolean isManagerOrAdmin = currentUser.getRole() == Role.ADMIN
                || project.getManager().getId().equals(currentUser.getId());
        boolean isAssignee = task.getAssignee() != null
                && task.getAssignee().getId().equals(currentUser.getId());

        if (!isManagerOrAdmin && !isAssignee) {
            throw new ForbiddenException("Only the assignee, project manager, or admin can update task status");
        }

        task.setStatus(request.status());
        Task saved = taskRepository.save(task);
        taskStatusUpdatedCounter.increment();
        return toResponse(saved);
    }

    @Transactional
    public void deleteTask(Long taskId, String userEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + taskId));
        projectService.getProjectAndVerifyManagerOrAdmin(task.getProject().getId(), userEmail);
        taskRepository.delete(task);
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getProject().getId(),
                task.getAssignee() != null ? task.getAssignee().getId() : null,
                task.getAssignee() != null ? task.getAssignee().getName() : null,
                task.getPriority(),
                task.getDueDate(),
                task.getStatus()
        );
    }
}
