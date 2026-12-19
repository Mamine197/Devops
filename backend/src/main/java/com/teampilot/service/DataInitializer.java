package com.teampilot.service;

import com.teampilot.model.*;
import com.teampilot.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final DailyReportRepository dailyReportRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskRepository taskRepository,
            DailyReportRepository dailyReportRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.dailyReportRepository = dailyReportRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = createUser("Mohammed Amine Nabil", "admin@teampilot.ai", "Admin123!", Role.ADMIN);
        User pm = createUser("Sarah Benali", "sarah@teampilot.ai", "Chef123!", Role.PROJECT_MANAGER);
        User jad = createUser("Jad Chakiri Charif", "jad@teampilot.ai", "Member123!", Role.MEMBER);
        User mouad = createUser("Mouad Handaji", "mouad@teampilot.ai", "Member123!", Role.MEMBER);
        User zakaria = createUser("Zakaria Laalyej", "zakaria@teampilot.ai", "Member123!", Role.MEMBER);

        Project p1 = new Project();
        p1.setName("TeamPilot AI");
        p1.setDescription("Plateforme intelligente de gestion de projets IT et assistant IA.");
        p1.setStartDate(LocalDate.now().minusDays(10));
        p1.setDueDate(LocalDate.now().plusDays(14));
        p1.setStatus(ProjectStatus.ACTIVE);
        p1.setManager(pm);
        p1 = projectRepository.save(p1);

        projectMemberRepository.save(new ProjectMember(p1, pm));
        projectMemberRepository.save(new ProjectMember(p1, jad));
        projectMemberRepository.save(new ProjectMember(p1, mouad));
        projectMemberRepository.save(new ProjectMember(p1, zakaria));

        Project p2 = new Project();
        p2.setName("Refonte Portail RH");
        p2.setDescription("Modernisation du portail RH interne et SSO.");
        p2.setStartDate(LocalDate.now().minusDays(5));
        p2.setDueDate(LocalDate.now().plusDays(30));
        p2.setStatus(ProjectStatus.ACTIVE);
        p2.setManager(pm);
        p2 = projectRepository.save(p2);
        projectMemberRepository.save(new ProjectMember(p2, pm));
        projectMemberRepository.save(new ProjectMember(p2, mouad));

        Task t1 = createTask("Créer endpoint login JWT", "Authentification stateless JWT + BCrypt", p1, jad, TaskPriority.HIGH, LocalDate.now().minusDays(1), TaskStatus.TODO);
        createTask("Maquette dashboard Angular", "Widgets KPI et progression", p1, mouad, TaskPriority.MEDIUM, LocalDate.now().plusDays(3), TaskStatus.TODO);
        createTask("Dockerfile backend multi-étapes", "Build Maven + JRE non-root", p1, zakaria, TaskPriority.HIGH, LocalDate.now().plusDays(1), TaskStatus.IN_PROGRESS);
        createTask("Formulaire Daily Stand-up", "Saisie réalisé, prévu et blocages", p1, mouad, TaskPriority.MEDIUM, LocalDate.now().plusDays(2), TaskStatus.IN_PROGRESS);
        createTask("Squelette du dépôt Git", "Structure monorepo et CI initiale", p1, admin, TaskPriority.LOW, LocalDate.now().minusDays(5), TaskStatus.DONE);

        DailyReport r1 = new DailyReport();
        r1.setProject(p1);
        r1.setAuthor(zakaria);
        r1.setReportDate(LocalDate.now().minusDays(1));
        r1.setAccomplished("Pipeline CI Maven/npm configuré");
        r1.setPlanned("Finaliser les manifestes Kubernetes et Loki");
        Blocker b1 = new Blocker();
        b1.setReport(r1);
        b1.setDescription("Accès VM staging non encore fourni");
        b1.setStatus(BlockerStatus.OPEN);
        r1.getBlockers().add(b1);
        dailyReportRepository.save(r1);

        DailyReport r2 = new DailyReport();
        r2.setProject(p1);
        r2.setAuthor(jad);
        r2.setReportDate(LocalDate.now());
        r2.setAccomplished("Service AiProvider et MockAiProvider implémentés");
        r2.setPlanned("Tests JUnit sur l'authentification et les tâches");
        Blocker b2 = new Blocker();
        b2.setReport(r2);
        b2.setDescription("Quota API IA externe dépassé sur clé de test");
        b2.setLinkedTask(t1);
        b2.setStatus(BlockerStatus.OPEN);
        r2.getBlockers().add(b2);
        dailyReportRepository.save(r2);
    }

    private User createUser(String name, String email, String rawPassword, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setActive(true);
        return userRepository.save(u);
    }

    private Task createTask(String title, String desc, Project project, User assignee,
                            TaskPriority priority, LocalDate dueDate, TaskStatus status) {
        Task t = new Task();
        t.setTitle(title);
        t.setDescription(desc);
        t.setProject(project);
        t.setAssignee(assignee);
        t.setPriority(priority);
        t.setDueDate(dueDate);
        t.setStatus(status);
        return taskRepository.save(t);
    }
}
