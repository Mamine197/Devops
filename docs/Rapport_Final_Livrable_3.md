# Rapport Final (Livrable 3) — TeamPilot AI

**Projet DevOps — Groupe G2**  
**Dépôt GitHub :** `https://github.com/iir26-S1/devops-2026-g2-projet-group-2`  
Dépôt de l'équipe où s'exécute le CI/CD (Azure Pipelines) : https://github.com/Mamine197/Devops  
**Équipe :**
- **Mohammed Amine Nabil** (Chef de projet)
- **Jad Chakiri Charif**
- **Mouad Handaji**
- **Zakaria Laalyej**

---

## 1. Présentation, Problématique et Objectifs

**TeamPilot AI** (*Intelligent IT Project Management & Team Assistant*) est une plateforme web destinée aux équipes informatiques pour centraliser :
- la gestion des projets et des membres ;
- la gestion des tâches et le suivi visuel sur tableau Kanban ;
- la saisie et la consultation des comptes rendus quotidiens (**Daily Stand-up**) et des blocages ;
- un tableau de bord analytique (avancement, retards, blocages) ;
- un **assistant intelligent** qui synthétise les Daily Stand-up, regroupe les blocages similaires et propose des recommandations de suivi vérifiables (avec dégradation gracieuse si le fournisseur IA est indisponible).

Le projet met en œuvre une chaîne DevOps complète et reproductible : planification agile, gestion collaborative du code, intégration continue (CI), tests automatisés et couverture, analyse qualité/sécurité, conteneurisation, orchestration Kubernetes, Infrastructure as Code (Terraform), déploiement continu (CD) et observabilité (Prometheus, Grafana, Loki, Promtail).

---

## 2. Architecture Technique et Modèle de Données

### 2.1 Architecture logique
```
Navigateur (Utilisateur)
   └─► Frontend Angular 18 / Nginx (:4200 / :80)
          └─► API REST Spring Boot 3 / Java 17 (:8080)
                 ├─► MySQL 8 (:3306)
                 ├─► AiProvider (MockAiProvider par défaut | ExternalAiProvider configurable)
                 ├─► Actuator / Micrometer (/actuator/prometheus) ──► Prometheus ──► Grafana (:3000)
                 └─► Logs JSON (LogstashEncoder) ──► Promtail ──► Loki (:3100) ──► Grafana (:3000)
```

### 2.2 Modèle de données (JPA / MySQL 8)
- `User` : `id`, `name`, `email`, `passwordHash` (BCrypt), `role` (`ADMIN`, `PROJECT_MANAGER`, `MEMBER`), `active`, `createdAt`
- `Project` : `id`, `name`, `description`, `startDate`, `dueDate`, `status` (`ACTIVE`, `COMPLETED`, `ARCHIVED`), `manager`
- `ProjectMember` : `id`, `project`, `user` (contrainte d'unicité `(project_id, user_id)`)
- `Task` : `id`, `title`, `description`, `project`, `assignee`, `priority` (`HIGH`, `MEDIUM`, `LOW`), `dueDate`, `status` (`TODO`, `IN_PROGRESS`, `DONE`)
- `DailyReport` : `id`, `project`, `author`, `reportDate`, `accomplished`, `planned`
- `Blocker` : `id`, `report`, `description`, `linkedTask`, `status` (`OPEN`, `RESOLVED`)
- `AiSummary` : `id`, `project`, `generatedAt`, `content`, `type` (`SUMMARY`, `BLOCKERS`, `RECOMMENDATIONS`)

---

## 3. Réalisation des User Stories (Backlog & Critères d'Acceptation)

| ID | Titre | Priorité | SP | Statut | Implémentation & Critères validés |
|---|---|---|---|---|---|
| **US01** | Authentification JWT | Must | 5 | ✅ Terminé | `AuthController`, `JwtService`, `SecurityConfig`, `LoginComponent`, `jwtInterceptor`. Erreur 401 si identifiants invalides, endpoints protégés. |
| **US02** | Gestion des utilisateurs | Must | 5 | ✅ Terminé | `UserController`, `UserService`, `UsersComponent`. CRUD comptes, attribution de rôle, BCrypt, compte désactivé bloqué au login. |
| **US03** | Gestion des projets | Must | 5 | ✅ Terminé | `ProjectController`, `ProjectService`, `ProjectsComponent`. Création, consultation, modification/clôture, progression calculée. |
| **US04** | Membres du projet | Must | 3 | ✅ Terminé | `ProjectMember`, `addMember` / `removeMember`. Accès aux données strictement limité aux membres autorisés côté serveur. |
| **US05** | Création et affectation de tâches | Must | 5 | ✅ Terminé | `TaskController`, `TaskService`, modal de création dans `KanbanComponent`. Titre, priorité, responsable, échéance et statut persistés. |
| **US06** | Mise à jour du statut des tâches | Must | 3 | ✅ Terminé | Endpoint `PATCH /api/tasks/{id}/status`. Statuts `TODO` / `IN_PROGRESS` / `DONE`, contrôle des droits (responsable, chef de projet ou admin). |
| **US07** | Tableau Kanban | Must | 5 | ✅ Terminé | `KanbanComponent` : 3 colonnes (« À faire », « En cours », « Terminée »), priorité, responsable, échéance et changement de statut immédiat. |
| **US08** | Saisie Daily Stand-up | Must | 5 | ✅ Terminé | `DailyReportController`, `DailyComponent`. Validation `réalisé` / `prévu` obligatoires, ajout de blocages liés ou non à une tâche. |
| **US09** | Consultation des Daily Stand-up | Must | 3 | ✅ Terminé | Liste filtrable par date (`?date=YYYY-MM-DD`), accès restreint au projet. |
| **US10** | Dashboard de suivi | Must | 5 | ✅ Terminé | `DashboardService`, `DashboardComponent`. Compteurs par statut, taux d'avancement, tâches en retard, blocages ouverts. |
| **US11** | Résumé IA des Daily | Must | 5 | ✅ Terminé | `AiAssistantService`, `MockAiProvider`, `ExternalAiProvider`. Résumé basé sur les données autorisées ; mode dégradé gracieux si IA indisponible. |
| **US12** | Regroupement des blocages IA | Must | 5 | ✅ Terminé | Regroupement thématique explicable avec sources vérifiables (date et auteur du Daily). |
| **US13** | Recommandations IA de suivi | Should | 3 | ✅ Terminé | Suggestions vérifiables avec boutons `Valider` / `Ignorer` dans `AiAssistantComponent` ; aucune modification automatique sans validation humaine. |
| **US14** | Notifications internes | Should | 5 | ⏭️ Optionnel | Hors périmètre MVP conformément au principe directeur du cahier des charges. |
| **US15** | Calendrier / Gantt | Could | 8 | ⏭️ Optionnel | Hors périmètre MVP conformément au principe directeur du cahier des charges. |
| **US16** | Pipeline CI | Must | 5 | ✅ Terminé | `.github/workflows/ci.yml` : build Maven, build Angular, exécution automatique sur `push` et `pull_request` vers `main`. |
| **US17** | Qualité, couverture & sécurité | Must | 5 | ✅ Terminé | JaCoCo >= 70 %, Jest `--coverage`, `sonar-project.properties`, scan Trivy, `dependabot.yml`, aucun secret en clair dans Git. |
| **US18** | Conteneurisation Docker & GHCR | Must | 5 | ✅ Terminé | Dockerfiles multi-étapes (`backend/Dockerfile`, `frontend/Dockerfile`), `docker-compose.yml`, publication GHCR dans `cd.yml`. |
| **US19** | Kubernetes & Terraform (IaC) | Must | 8 | ✅ Terminé | Manifestes `k8s/00-namespace.yaml` à `05-ingress.yaml` (probes liveness/readiness, limits) et `infra/terraform/` (namespace, ConfigMap, Secret). |
| **US20** | Déploiement continu (CD) | Must | 5 | ✅ Terminé | `.github/workflows/cd.yml`, scripts `scripts/deploy.sh`, `scripts/rollback.sh`, `scripts/smoke-test.sh`, documentation `docs/deploiement.md`. |
| **US21** | Monitoring & Logging | Must | 5 | ✅ Terminé | Actuator/Micrometer -> Prometheus + règles d'alerte (`alert-rules.yml`), logs JSON -> Promtail -> Loki, dashboard Grafana provisionné. |
| **US22** | Documentation & Rapport final | Must | 3 | ✅ Terminé | `README.md`, `docs/architecture.md`, `docs/deploiement.md`, `docs/livrables-correspondance.md`, Swagger UI et présent rapport final. |

---

## 4. Chaîne DevOps, Tests et Qualité

### 4.1 Tests et Couverture
- **Backend** (`mvn -B verify`) :
  - Tests unitaires (`MockAiProviderTest`) et tests d'intégration (`AuthAndSecurityIntegrationTest`, `ProjectAndTaskIntegrationTest`, `DailyDashboardAiIntegrationTest`).
  - Seuil JaCoCo configuré à **>= 70 %** d'instructions couvertes (`jacoco:check` bloquant).
  - Rapports Surefire et JaCoCo générés et archivés en artefacts CI.
- **Frontend** (`npm test -- --ci`) :
  - 5 suites de tests Jest (11 tests) couvrant `AuthService`, `ApiService`, `LoginComponent`, `KanbanComponent` et `AiAssistantComponent`.
  - Rapport de couverture généré dans `frontend/coverage/` et archivé en artefact CI.

### 4.2 Qualité et Sécurité (DevSecOps)
- Analyse statique SonarQube configurée via `sonar-project.properties` et déclenchée dans `ci.yml` (lorsque `SONAR_HOST_URL` et `SONAR_TOKEN` sont configurés).
- Scan des vulnérabilités d'images Docker via **Trivy** dans `ci.yml`.
- Mises à jour automatisées des dépendances via **Dependabot** (`.github/dependabot.yml`).
- Secrets externalisés via `.env` (modèle `.env.example`), GitHub Secrets et Secrets Kubernetes/Terraform.

### 4.3 Conteneurisation, Orchestration et IaC
- **Docker Compose** (`docker compose up -d --build`) lance 7 services sur le réseau `teampilot-net` avec healthchecks et volumes nommés (`mysql_data`, `grafana_data`).
- **Kubernetes** (`k8s/`) définit le namespace `teampilot`, les secrets/configmaps, le PVC MySQL, les déploiements avec sondes `livenessProbe` / `readinessProbe` (`/actuator/health/liveness` et `/readiness`) et l'Ingress.
- **Terraform** (`infra/terraform/`) provisionne les ressources Kubernetes (`namespace`, `ConfigMap`, `Secret`) sans secret en clair dans le code. Le script `scripts/deploy.sh` préserve les secrets déjà provisionnés par Terraform lors des déploiements.

### 4.4 Observabilité (Prometheus, Grafana, Loki, Promtail)
- **Métriques** : Disponibilité (`up`), taux d'erreurs HTTP 5xx, latence p95, requêtes/s, mémoire JVM, et métriques métier (`teampilot_tasks_created_total`, `teampilot_daily_reports_submitted_total`).
- **Alertes** (`monitoring/alert-rules.yml`) : `BackendServiceDown` et `HighHttp5xxErrorRate`.
- **Logs** : Logs structurés JSON via Logstash Logback Encoder, collectés par Promtail vers Loki et visualisables dans Grafana.

---

## 5. Justification des Choix Techniques

1. **Loki + Promtail plutôt que la stack ELK** : empreinte mémoire nettement plus faible et adaptée aux environnements Docker local et K3s de staging, tout en s'intégrant nativement dans Grafana.
2. **`AiProvider` + `MockAiProvider`** : permet des tests CI déterministes sans appel réseau ni coût d'API, tout en autorisant le branchement d'un LLM externe en production via variables d'environnement et en garantissant une dégradation gracieuse.
3. **Terraform centré sur les ressources Kubernetes** : en l'absence de fournisseur cloud payant, le périmètre IaC cible le provisionnement reproductible du namespace, de la configuration et des secrets sur le cluster Kubernetes (K3s/Kind/Minikube).

---

## 6. Démarrage et Vérification

```bash
cp .env.example .env
docker compose up -d --build
./scripts/smoke-test.sh http://localhost:8080
```

- **Frontend Angular** : `http://localhost:4200`
- **Swagger / OpenAPI** : `http://localhost:8080/swagger-ui.html`
- **Healthcheck Actuator** : `http://localhost:8080/actuator/health`
- **Grafana** : `http://localhost:3000` (`admin` / `admin`)
- **Prometheus** : `http://localhost:9090`

**Comptes de démonstration :**
- Chef de projet : `sarah@teampilot.ai` / `Chef123!`
- Administrateur : `admin@teampilot.ai` / `Admin123!`
- Membre : `jad@teampilot.ai` / `Member123!`
