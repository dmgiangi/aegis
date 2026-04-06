#!/usr/bin/env bash

set -euo pipefail

cleanup() {
  docker compose down
}

trap cleanup INT TERM

docker compose up -d
docker compose ps

echo "Aegis local infrastructure is running. Press Ctrl+C to stop it."

while true; do
  sleep 1
done
