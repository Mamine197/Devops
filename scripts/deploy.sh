#!/usr/bin/env bash
set -euo pipefail

NAMESPACE="${NAMESPACE:-teampilot}"
IMAGE_TAG="${IMAGE_TAG:-latest}"
IMAGE_REPO="${IMAGE_REPO:-ghcr.io/mamine197/devops}"

echo "Déploiement de TeamPilot AI (tag: ${IMAGE_TAG}) sur le namespace ${NAMESPACE}..."
kubectl apply -f k8s/00-namespace.yaml

# Ne pas écraser les secrets/configmaps déjà provisionnés par Terraform
if ! kubectl get secret teampilot-secrets -n "${NAMESPACE}" >/dev/null 2>&1; then
  echo "Application du ConfigMap/Secret par défaut (aucun secret Terraform détecté)..."
  kubectl apply -f k8s/01-config-secret.yaml
else
  echo "Secret teampilot-secrets déjà présent (provisionné par Terraform) : conservé."
fi

kubectl apply -f k8s/02-mysql.yaml
kubectl apply -f k8s/03-backend.yaml
kubectl apply -f k8s/04-frontend.yaml
kubectl apply -f k8s/05-ingress.yaml

if [ "${IMAGE_TAG}" != "latest" ]; then
  kubectl set image deployment/teampilot-backend backend="${IMAGE_REPO}/backend:${IMAGE_TAG}" -n "${NAMESPACE}"
  kubectl set image deployment/teampilot-frontend frontend="${IMAGE_REPO}/frontend:${IMAGE_TAG}" -n "${NAMESPACE}"
fi

kubectl rollout status deployment/teampilot-backend -n "${NAMESPACE}" --timeout=180s
kubectl rollout status deployment/teampilot-frontend -n "${NAMESPACE}" --timeout=120s
echo "Déploiement terminé avec succès."
