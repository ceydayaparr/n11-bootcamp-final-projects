#!/bin/bash
# Tüm servislerin Docker image'larını Jib ile üretir.
# Yerel Docker daemon'a push eder (registry'ye DEĞİL).

set -e

SERVICES=(
    "discovery-server"
    "config-server"
    "api-gateway"
    "user-service"
    "product-service"
    "stock-service"
    "order-service"
    "payment-service"
    "shopping-cart-service"
)

echo "Building Docker images with Jib (no Dockerfile)..."
echo ""

for svc in "${SERVICES[@]}"; do
    echo "=========================================="
    echo "Building: $svc"
    echo "=========================================="
    (cd "$svc" && mvn -q compile jib:dockerBuild) || {
        echo "FAILED: $svc"
        exit 1
    }
    echo "Built: bootcamp/$svc:0.0.1-SNAPSHOT"
    echo ""
done

echo "=========================================="
echo "All images built successfully!"
echo "=========================================="
docker images | grep "^bootcamp/" | head -20
