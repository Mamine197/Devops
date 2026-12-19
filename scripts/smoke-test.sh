#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${1:-http://localhost:8080}"
MAX_RETRIES=20
SLEEP_SEC=3

echo "Smoke test sur ${BASE_URL}/actuator/health..."
for i in $(seq 1 ${MAX_RETRIES}); do
  if response=$(curl -fsS "${BASE_URL}/actuator/health" 2>/dev/null); then
    if echo "${response}" | grep -q '"status":"UP"'; then
      echo "Smoke test OK: ${response}"
      exit 0
    fi
  fi
  echo "Tentative ${i}/${MAX_RETRIES} en attente..."
  sleep ${SLEEP_SEC}
done

echo "Échec du smoke test sur ${BASE_URL}/actuator/health"
exit 1
