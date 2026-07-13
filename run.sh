#!/usr/bin/env bash
# Production startup for the UNZA Cattle Tracker Spring Boot API.
# Usage:
#   1. Copy env.example to .env and fill in values
#   2. source .env
#   3. ./run.sh
#
# Or pass env vars inline:
#   JWT_SECRET=... DB_PASSWORD=... ./run.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

JAR=$(find target -maxdepth 1 -name "cattle-tracker-api-*.jar" ! -name "*sources*" 2>/dev/null | head -1)

if [ -z "$JAR" ]; then
    echo "No JAR found. Building now..."
    mvn package -DskipTests -q
    JAR=$(find target -maxdepth 1 -name "cattle-tracker-api-*.jar" ! -name "*sources*" | head -1)
fi

if [ -z "$JWT_SECRET" ] || [ "$JWT_SECRET" = "CHANGE_ME_GENERATE_WITH_openssl_rand_hex_32" ]; then
    echo "WARNING: JWT_SECRET is not set or is using the placeholder. Set a real secret for production."
fi

if [ -z "$DB_PASSWORD" ] || [ "$DB_PASSWORD" = "CHANGE_ME" ]; then
    echo "WARNING: DB_PASSWORD is not set or is using the placeholder."
fi

echo "Starting $JAR on port ${PORT:-8080}..."
exec java \
    -Djava.security.egd=file:/dev/./urandom \
    -XX:+UseContainerSupport \
    -XX:MaxRAMPercentage=75.0 \
    -jar "$JAR"
