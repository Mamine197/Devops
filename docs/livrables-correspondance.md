# Correspondance des Livrables DevOps — TeamPilot AI

Ce document relie chaque exigence du projet DevOps aux artefacts présents dans le dépôt.

## 1. Planification et conception
- **Spécifications fonctionnelles et techniques** : [Cahier_de_Charge.pdf](Cahier_de_Charge.pdf), [Sujet_description_TeamPilotAI.pdf](Sujet_description_TeamPilotAI.pdf), [architecture.md](architecture.md)
- **Maquettes des user stories** : [docs/Livrable 2/maquettes/](Livrable%202/maquettes) (`m1_connexion.png` à `m6_assistant_ia.png`)
- **Backlog de produit (Epics, User Stories, tâches, estimations)** : [Backlog_TeamPilot_AI.xlsx](Livrable%202/Backlog_TeamPilot_AI.xlsx) et [Livrable_2_TeamPilot_AI.pdf](Livrable%202/Livrable_2_TeamPilot_AI.pdf) (Section 4)
- **Plan des sprints et suivi** : [Livrable_2_TeamPilot_AI.pdf](Livrable%202/Livrable_2_TeamPilot_AI.pdf) (Section 5) et feuilles `Suivi` / `Burndown` de [Backlog_TeamPilot_AI.xlsx](Livrable%202/Backlog_TeamPilot_AI.xlsx)

## 2. Gestion du code
- **Structure monorepo** : `backend/`, `frontend/`, `infra/terraform/`, `k8s/`, `monitoring/`, `scripts/`, `docs/`, `.github/`
- **Conventions Git** : Branches `feature/US-<id>-<desc>`, `fix/`, `docs/`, `ci/`, `chore/` ; commits Conventional Commits ; modèle de PR dans [.github/pull_request_template.md](../.github/pull_request_template.md)
- **Documentation locale** : [README.md](../README.md)

## 3. Intégration continue (CI)
- **Pipeline Azure Pipelines (et référence GitHub Actions)** : [azure-pipelines.yml](../azure-pipelines.yml) déclenché automatiquement sur chaque `push` et sur chaque `pull_request` vers `main`, exécuté sur un agent self-hosted Ubuntu (pool `"Default"`) pour le dépôt `Mamine197/Devops` ; [.github/workflows/ci.yml](../.github/workflows/ci.yml) est conservé comme référence

## 4. Tests automatisés et qualité
- **Tests unitaires & d'intégration backend** : `backend/src/test/java/com/teampilot/` (JUnit 5, Mockito, Spring Boot Test)
- **Tests unitaires frontend** : `frontend/src/app/**/*.spec.ts` (Jest)
- **Rapports automatiques** : Surefire (`backend/target/surefire-reports`), JaCoCo >= 70 % (`backend/target/site/jacoco`), Jest (`frontend/coverage`) publiés comme artefacts CI
- **Qualité & Sécurité** : [sonar-project.properties](../sonar-project.properties) (SonarQube), scan Trivy dans `ci.yml` et [.github/dependabot.yml](../.github/dependabot.yml)

## 5. Conteneurisation et orchestration
- **Dockerfiles & Registre GHCR** : [backend/Dockerfile](../backend/Dockerfile), [frontend/Dockerfile](../frontend/Dockerfile), publication GHCR dans [.github/workflows/cd.yml](../.github/workflows/cd.yml)
- **Docker Compose** : [docker-compose.yml](../docker-compose.yml) (services applicatifs, MySQL 8, réseau `teampilot-net`, volumes nommés, healthchecks)
- **Kubernetes** : `k8s/00-namespace.yaml` à `k8s/05-ingress.yaml`

## 6. Infrastructure as Code
- **Terraform** : [infra/terraform/main.tf](../infra/terraform/main.tf), [variables.tf](../infra/terraform/variables.tf), [outputs.tf](../infra/terraform/outputs.tf)

## 7. Déploiement continu (CD)
- **Pipeline CD** : [azure-pipelines.yml](../azure-pipelines.yml) (stage `CD`, sur `main`) ; [.github/workflows/cd.yml](../.github/workflows/cd.yml) conservé comme référence
- **Scripts de déploiement, vérification et rollback** : [scripts/deploy.sh](../scripts/deploy.sh), [scripts/smoke-test.sh](../scripts/smoke-test.sh), [scripts/rollback.sh](../scripts/rollback.sh)
- **Documentation déploiement** : [docs/deploiement.md](deploiement.md)

### Exécution CI/CD (Azure Pipelines)
Le CI/CD est exécuté par **Azure Pipelines** (agent self-hosted Ubuntu, pool `"Default"`) sur le dépôt `Mamine197/Devops`. Les workflows `.github/workflows/` sont conservés comme référence.

Variables du Variable Group Azure DevOps `teampilot-secrets` :
- `GHCR_USER`
- `GHCR_TOKEN` (PAT GitHub avec `write:packages`)
- `SONAR_HOST_URL`
- `SONAR_TOKEN`
- `STAGING_URL`
- `KUBECONFIG_B64` (Secure File ou variable secrète si un cluster existe)

## 8. Monitoring et logging
- **Prometheus & Alerting** : [monitoring/prometheus.yml](../monitoring/prometheus.yml), [monitoring/alert-rules.yml](../monitoring/alert-rules.yml)
- **Logging (Loki + Promtail)** : [monitoring/promtail-config.yml](../monitoring/promtail-config.yml), logs JSON dans [logback-spring.xml](../backend/src/main/resources/logback-spring.xml)
- **Tableaux de bord Grafana** : [monitoring/grafana/dashboards/teampilot-dashboard.json](../monitoring/grafana/dashboards/teampilot-dashboard.json)
