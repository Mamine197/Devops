# TeamPilot AI

**Intelligent IT Project Management & Team Assistant**

TeamPilot AI est une plateforme web de gestion de projets informatiques centralisant projets, tâches (Kanban), comptes rendus quotidiens (Daily Stand-up), tableau de bord et un assistant IA pour la synthèse et le regroupement des blocages.

## Architecture

- **Frontend** : Angular 18, Nginx, tests unitaires avec Jest
- **Backend** : Spring Boot 3 (Java 17, Maven), Spring Security + JWT, Spring Data JPA, Actuator/Micrometer, OpenAPI/Swagger, JaCoCo (>= 70%)
- **Base de données** : MySQL 8
- **Assistant IA** : Interface `AiProvider` (`MockAiProvider` par défaut, fournisseur externe configurable via `AI_PROVIDER` / `AI_API_KEY`)
- **Observabilité** : Prometheus, Grafana, Loki, Promtail
- **DevOps** : GitHub Actions (CI/CD), Docker & Docker Compose, GHCR, Trivy, Dependabot, Kubernetes (`k8s/`), Terraform (`infra/terraform/`)

## Démarrage rapide (Docker Compose)

1. Copier `.env.example` vers `.env` et adapter les variables si nécessaire :
   ```bash
   cp .env.example .env
   ```
2. Lancer toute la pile :
   ```bash
   docker compose up -d --build
   ```
3. Accès aux services :
   - **Application Web (Frontend)** : http://localhost:4200
   - **API Backend & Swagger UI** : http://localhost:8080/swagger-ui.html
   - **Actuator Health / Prometheus** : http://localhost:8080/actuator/health
   - **Prometheus** : http://localhost:9090
   - **Grafana** : http://localhost:3000 (`admin` / `admin`)

## Comptes de démonstration (initialisés au démarrage)

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | `admin@teampilot.ai` | `Admin123!` |
| Chef de projet | `sarah@teampilot.ai` | `Chef123!` |
| Membre | `jad@teampilot.ai` | `Member123!` |
| Membre | `mouad@teampilot.ai` | `Member123!` |

## Développement local

### Backend
```bash
cd backend
mvn spring-boot:run
# Tests et couverture JaCoCo
mvn verify
```

### Frontend
```bash
cd frontend
npm ci
npm start
# Tests Jest
npm test
```

## Documentation complémentaire

- [Architecture](docs/architecture.md)
- [Déploiement et Rollback](docs/deploiement.md)
- [Cahier des charges](docs/Cahier_de_Charge.pdf)
- [Livrable 2](docs/Livrable%202/Livrable_2_TeamPilot_AI.pdf)
