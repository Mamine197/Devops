package com.teampilot.service;

import com.teampilot.dto.ProjectDtos.MemberDto;
import com.teampilot.dto.ProjectDtos.ProjectRequest;
import com.teampilot.dto.ProjectDtos.ProjectResponse;
import com.teampilot.exception.BadRequestException;
import com.teampilot.exception.ForbiddenException;
import com.teampilot.exception.ResourceNotFoundException;
import com.teampilot.model.*;
import com.teampilot.repository.ProjectMemberRepository;
import com.teampilot.repository.ProjectRepository;
import com.teampilot.repository.TaskRepository;
import com.teampilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            TaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> listProjects(String userEmail) {
        User user = getUserByEmail(userEmail);
        List<Project> projects = (user.getRole() == Role.ADMIN)
                ? projectRepository.findAll()
                : projectRepository.findVisibleToUser(user.getId());
        return projects.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long projectId, String userEmail) {
        Project project = getProjectAndVerifyAccess(projectId, userEmail);
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse createProject(ProjectRequest request, String userEmail) {
        User manager = getUserByEmail(userEmail);
        if (manager.getRole() == Role.MEMBER) {
            throw new ForbiddenException("Only project managers or admins can create projects");
        }
        Project project = new Project();
        project.setName(request.name());
        project.setDescription(request.description());
        project.setStartDate(request.startDate());
        project.setDueDate(request.dueDate());
        project.setStatus(request.status() != null ? request.status() : ProjectStatus.ACTIVE);
        project.setManager(manager);
        Project saved = projectRepository.save(project);
        projectMemberRepository.save(new ProjectMember(saved, manager));
        return toResponse(saved);
    }

    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectRequest request, String userEmail) {
        Project project = getProjectAndVerifyManagerOrAdmin(projectId, userEmail);
        project.setName(request.name());
        project.setDescription(request.description());
        project.setStartDate(request.startDate());
        project.setDueDate(request.dueDate());
        if (request.status() != null) {
            project.setStatus(request.status());
        }
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse addMember(Long projectId, Long userId, String userEmail) {
        Project project = getProjectAndVerifyManagerOrAdmin(projectId, userEmail);
        User memberUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new BadRequestException("User is already a member of this project");
        }
        projectMemberRepository.save(new ProjectMember(project, memberUser));
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse removeMember(Long projectId, Long userId, String userEmail) {
        Project project = getProjectAndVerifyManagerOrAdmin(projectId, userEmail);
        if (project.getManager().getId().equals(userId)) {
            throw new BadRequestException("Cannot remove the project manager from the project");
        }
        ProjectMember member = projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found in project"));
        projectMemberRepository.delete(member);
        return toResponse(project);
    }

    public Project getProjectAndVerifyAccess(Long projectId, String userEmail) {
        User user = getUserByEmail(userEmail);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        if (user.getRole() == Role.ADMIN || project.getManager().getId().equals(user.getId())) {
            return project;
        }
        if (!projectMemberRepository.existsByProjectIdAndUserId(projectId, user.getId())) {
            throw new ForbiddenException("Access denied to project " + projectId);
        }
        return project;
    }

    public Project getProjectAndVerifyManagerOrAdmin(Long projectId, String userEmail) {
        User user = getUserByEmail(userEmail);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        if (user.getRole() != Role.ADMIN && !project.getManager().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the project manager or admin can perform this action");
        }
        return project;
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private ProjectResponse toResponse(Project project) {
        List<MemberDto> members = projectMemberRepository.findByProjectId(project.getId()).stream()
                .map(pm -> new MemberDto(
                        pm.getUser().getId(),
                        pm.getUser().getName(),
                        pm.getUser().getEmail(),
                        pm.getUser().getRole().name()))
                .toList();
        long totalTasks = taskRepository.findByProjectId(project.getId()).size();
        long doneTasks = taskRepository.countByProjectIdAndStatus(project.getId(), TaskStatus.DONE);
        int progress = totalTasks == 0 ? 0 : (int) Math.round((doneTasks * 100.0) / totalTasks);

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStartDate(),
                project.getDueDate(),
                project.getStatus(),
                project.getManager().getId(),
                project.getManager().getName(),
                members.size(),
                progress,
                members
        );
    }
}
