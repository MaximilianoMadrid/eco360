#!/usr/bin/env bash

set -euo pipefail

CONTAINER="eco360-kafka1"
BOOTSTRAP="kafka1:29092"

crear_topic() {

    local nombre="$1"
    local retencion="$2"

    echo "Creando topic: $nombre"

    docker exec "$CONTAINER" kafka-topics \
        --bootstrap-server "$BOOTSTRAP" \
        --create \
        --if-not-exists \
        --topic "$nombre" \
        --partitions 2 \
        --replication-factor 2 \
        --config retention.ms="$retencion" \
        --config cleanup.policy=delete

}

echo "=================================="
echo " ECO360 - CREACION DE TOPICOS"
echo "=================================="

# Topicos principales

crear_topic "eco360.pedidos.eventos" 604800000

crear_topic "eco360.inventario.eventos" 259200000

# Dead Letter Topics

crear_topic "eco360.pedidos.eventos.DLT" 1209600000

crear_topic "eco360.inventario.eventos.DLT" 1209600000

echo ""
echo "=================================="
echo " TOPICOS DISPONIBLES"
echo "=================================="

docker exec "$CONTAINER" kafka-topics \
    --bootstrap-server "$BOOTSTRAP" \
    --list

echo ""
echo "=================================="
echo " DETALLE DE TOPICOS"
echo "=================================="

docker exec "$CONTAINER" kafka-topics \
    --bootstrap-server "$BOOTSTRAP" \
    --describe \
    --topic 'eco360\..*'

echo ""
echo "Proceso finalizado correctamente."