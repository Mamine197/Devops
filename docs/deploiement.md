# Guide de Déploiement et Rollback — TeamPilot AI

## 1. Variables et Secrets requis

### Environnement local (`.env`)
Voir [.env.example](../.env.example).

### GitHub Secrets (CI/CD)
- `GHCR_TOKEN` (ou `GITHUB_TOKEN` automatique pour GHCR)
- `SONAR_TOKEN` / `SONAR_HOST_URL` (optionnel si SonarCloud/SonarQube activé)
- `KUBECONFIG` (fichier kubeconfig encodé en base64 pour le cluster K3s de staging)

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
