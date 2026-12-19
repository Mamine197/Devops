#!/usr/bin/env bash
set -euo pipefail

NAMESPACE="${NAMESPACE:-teampilot}"
IMAGE_TAG="${IMAGE_TAG:-latest}"

echo "Déploiement de TeamPilot AI (tag: ${IMAGE_TAG}) sur le namespace ${NAMESPACE}..."
kubectl apply -f k8s/

if [ "${IMAGE_TAG}" != "latest" ]; then
  kubectl set image deployment/teampilot-backend backend="ghcr.io/iir26-s1/devops-2026-g2-projet-group-2/backend:${IMAGE_TAG}" -n "${NAMESPACE}"
  kubectl set image deployment/teampilot-frontend frontend="ghcr.io/iir26-s1/devops-2026-g2-projet-group-2/frontend:${IMAGE_TAG}" -n "${NAMESPACE}"
fi

kubectl rollout status deployment/teampilot-backend -n "${NAMESPACE}" --timeout=180s
kubectl rollout status deployment/teampilot-frontend -n "${NAMESPACE}" --timeout=120s
echo "Déploiement terminé avec succès."
