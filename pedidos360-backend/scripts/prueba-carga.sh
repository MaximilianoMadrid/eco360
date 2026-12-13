#!/usr/bin/env bash

set -euo pipefail

# ==========================================
# ECO360 - PRUEBAS DE RENDIMIENTO KAFKA
# ==========================================

cd "$(dirname "${BASH_SOURCE[0]}")"

BOOTSTRAP="kafka1:29092,kafka2:29092,kafka3:29092"
CONTAINER="eco360-kafka1"
TOPIC="eco360-lab-carga"

# Directorio de resultados
mkdir -p resultados

FECHA=$(date +%Y%m%d-%H%M%S)

echo "========================================"
echo "ECO360 - PRUEBAS DE CARGA KAFKA"
echo "========================================"

echo ""
echo "Verificando conexion con Kafka..."

docker exec "$CONTAINER" kafka-topics \
  --bootstrap-server "$BOOTSTRAP" \
  --list

echo ""
echo "Creando topic de pruebas de carga..."

docker exec "$CONTAINER" kafka-topics \
  --bootstrap-server "$BOOTSTRAP" \
  --create \
  --if-not-exists \
  --topic "$TOPIC" \
  --partitions 3 \
  --replication-factor 3 \
  --config min.insync.replicas=2

echo ""
echo "Configurando retencion de 24 horas..."

docker exec "$CONTAINER" kafka-configs \
  --bootstrap-server "$BOOTSTRAP" \
  --entity-type topics \
  --entity-name "$TOPIC" \
  --alter \
    --add-config "retention.ms=86400000,cleanup.policy=delete,min.insync.replicas=2,unclean.leader.election.enable=false"

echo ""
echo "Verificando configuracion del topic..."

docker exec "$CONTAINER" kafka-topics \
  --bootstrap-server "$BOOTSTRAP" \
  --describe \
  --topic "$TOPIC"

echo ""
echo "========================================"
echo "PRUEBA A - CONFIGURACION BASE"
echo "========================================"
echo "Mensajes: 5000"
echo "Tamano: 200 bytes"
echo "Throughput objetivo: 1000 msg/s"
echo "Batch size: 16384"
echo "Linger: 0 ms"
echo ""

docker exec "$CONTAINER" kafka-producer-perf-test \
  --topic "$TOPIC" \
  --num-records 5000 \
  --record-size 200 \
  --throughput 1000 \
  --producer-props \
  bootstrap.servers="$BOOTSTRAP" \
  acks=all \
  batch.size=16384 \
  linger.ms=0 \
  buffer.memory=33554432 \
  2>&1 | tee "resultados/prueba-A-$FECHA.txt"

echo ""
echo "========================================"
echo "PRUEBA B - CONFIGURACION ALTERNATIVA"
echo "========================================"
echo "Mensajes: 5000"
echo "Tamano: 200 bytes"
echo "Throughput objetivo: 1000 msg/s"
echo "Batch size: 65536"
echo "Linger: 20 ms"
echo ""

docker exec "$CONTAINER" kafka-producer-perf-test \
  --topic "$TOPIC" \
  --num-records 5000 \
  --record-size 200 \
  --throughput 1000 \
  --producer-props \
  bootstrap.servers="$BOOTSTRAP" \
  acks=all \
  batch.size=65536 \
  linger.ms=20 \
  buffer.memory=33554432 \
  2>&1 | tee "resultados/prueba-B-$FECHA.txt"

echo ""
echo "========================================"
echo "OFFSETS FINALES DEL TOPIC"
echo "========================================"

docker exec "$CONTAINER" kafka-get-offsets \
  --bootstrap-server "$BOOTSTRAP" \
  --topic "$TOPIC"

echo ""
echo "========================================"
echo "PRUEBAS FINALIZADAS"
echo "========================================"
echo "Resultados guardados en scripts/resultados/"
echo "Comparar throughput y latencia."
echo "Kafka UI: http://localhost:8082"