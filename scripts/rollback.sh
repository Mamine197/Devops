#!/usr/bin/env bash
set -euo pipefail

NAMESPACE="${NAMESPACE:-teampilot}"

echo "Rollback des déploiements TeamPilot AI dans le namespace ${NAMESPACE}..."
kubectl rollout undo deployment/teampilot-backend -n "${NAMESPACE}"
kubectl rollout undo deployment/teampilot-frontend -n "${NAMESPACE}"

kubectl rollout status deployment/teampilot-backend -n "${NAMESPACE}" --timeout=180s
kubectl rollout status deployment/teampilot-frontend -n "${NAMESPACE}" --timeout=120s
echo "Rollback terminé."
