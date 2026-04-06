#!/usr/bin/env bash

set -euo pipefail

grafana_port="${AEGIS_GRAFANA_PORT:-3000}"
prometheus_port="${AEGIS_PROMETHEUS_PORT:-9090}"
loki_port="${AEGIS_LOKI_PORT:-3100}"
tempo_port="${AEGIS_TEMPO_PORT:-3200}"
otel_http_port="${AEGIS_OTEL_HTTP_PORT:-4318}"
otel_grpc_port="${AEGIS_OTEL_GRPC_PORT:-4317}"

curl --fail --silent --show-error "http://127.0.0.1:${grafana_port}/api/health" >/dev/null
curl --fail --silent --show-error "http://127.0.0.1:${prometheus_port}/-/healthy" >/dev/null
curl --fail --silent --show-error "http://127.0.0.1:${loki_port}/ready" >/dev/null
curl --fail --silent --show-error "http://127.0.0.1:${tempo_port}/ready" >/dev/null
curl --silent "http://127.0.0.1:${otel_http_port}" >/dev/null || true

python3 - <<'PY'
import socket
import os

host = "127.0.0.1"
port = int(os.environ.get("AEGIS_OTEL_GRPC_PORT", "4317"))

with socket.create_connection((host, port), timeout=5):
    pass
PY

echo "Observability endpoints are reachable."
