# Guide de Déploiement et Rollback — TeamPilot AI

## 1. Variables et Secrets requis

### Environnement local (`.env`)
Voir [.env.example](../.env.example).

### GitHub Secrets (CI/CD)
- `GHCR_TOKEN` (ou `GITHUB_TOKEN` automatique pour GHCR)
- `SONAR_TOKEN` / `SONAR_HOST_URL` (optionnel si SonarCloud/SonarQube activé)
- `KUBECONFIG` (fichier kubeconfig encodé en base64 pour le cluster K3s de staging)

### Azure Pipelines (CI/CD)
Le CI/CD est exécuté par **Azure Pipelines** ([azure-pipelines.yml](../azure-pipelines.yml)) sur un agent **self-hosted Ubuntu** (pool `"Default"`) connecté au dépôt `Mamine197/Devops` (`https://github.com/Mamine197/Devops`). Les workflows `.github/workflows/` sont conservés comme référence.

Variable Group Azure DevOps `teampilot-secrets` :
- `GHCR_USER` : identifiant GitHub utilisé pour pousser vers `ghcr.io/mamine197/devops`
- `GHCR_TOKEN` : PAT GitHub avec le scope `write:packages` (secret)
- `SONAR_HOST_URL` : URL de l'instance SonarQube (optionnel)
- `SONAR_TOKEN` : token d'analyse SonarQube (secret, optionnel)
- `STAGING_URL` : URL de l'environnement de staging pour le smoke test (à renseigner selon le cluster)
- `KUBECONFIG_B64` : Secure File ou variable secrète (encodée en base64) si un cluster Kubernetes existe

## 2. Déploiement Docker Compose (local / repli)

```bash
cp .env.example .env
docker compose up -d --build
./scripts/smoke-test.sh http://localhost:8080
```

## 3. Déploiement Kubernetes (Staging K3s / Kind / Minikube)

### Provisionnement initial via Terraform
```bash
cd infra/terraform
terraform init
terraform apply -var="mysql_password=..." -var="mysql_root_password=..." -var="jwt_secret=..."
```

### Déploiement des manifestes
```bash
./scripts/deploy.sh
```
Ou manuellement :
```bash
kubectl apply -f k8s/
kubectl rollout status deployment/teampilot-backend -n teampilot
kubectl rollout status deployment/teampilot-frontend -n teampilot
```

## 4. Vérification (Smoke Test)

```bash
./scripts/smoke-test.sh http://localhost:8080
```
Vérifie que `/actuator/health` retourne HTTP 200 avec `"status":"UP"`.

## 5. Procédure de Rollback

En cas d'anomalie après déploiement :
```bash
./scripts/rollback.sh
```
Ce script exécute `kubectl rollout undo` sur les déploiements `teampilot-backend` et `teampilot-frontend` dans le namespace `teampilot` et vérifie l'état de santé.
