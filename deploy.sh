#!/bin/bash
set -euo pipefail

NGINX_CONF="./nginx/default.conf"
NGINX_CONF_BAK="${NGINX_CONF}.bak"

# ─── Helpers ──────────────────────────────────────────────────────────────────

log()  { echo "[$(date '+%H:%M:%S')] $*"; }
err()  { echo "[$(date '+%H:%M:%S')] ERROR: $*" >&2; }

rollback() {
    err "Rolling back changes..."

    if [ -f "$NGINX_CONF_BAK" ]; then
        mv "$NGINX_CONF_BAK" "$NGINX_CONF"
        log "nginx.conf restored from backup."

        if docker exec maranatha-nginx-router nginx -t 2>/dev/null; then
            docker exec maranatha-nginx-router nginx -s reload
            log "Nginx reloaded with original config."
        else
            err "Nginx config validation failed even after rollback. Manual intervention required."
        fi
    fi

    log "Stopping faulty containers for color '$TARGET'..."
    docker compose stop "backend-$TARGET" "frontend-$TARGET"

    err "Rollback complete. Active environment is still '$ACTIVE'."
    exit 1
}

# ─── Main ─────────────────────────────────────────────────────────────────────

log "=== Starting Blue-Green Deploy ==="

# 1. Identify the currently active color
if grep -q "maranatha-api-blue" "$NGINX_CONF"; then
    ACTIVE="blue"
    TARGET="green"
else
    ACTIVE="green"
    TARGET="blue"
fi

log "Active color  : $ACTIVE"
log "Target color  : $TARGET"

# 2. Back up nginx.conf before any modifications
cp "$NGINX_CONF" "$NGINX_CONF_BAK"
log "nginx.conf backed up to $NGINX_CONF_BAK"

# 3. Build and start the new version
log "Building and starting '$TARGET' containers..."
docker compose up -d --build "backend-$TARGET" "frontend-$TARGET" router

# 4. Health check — wait for both backend and frontend to be ready
log "Running health check on '$TARGET'..."
MAX_ATTEMPTS=30
ATTEMPT=1
BACKEND_HEALTHY=false
FRONTEND_HEALTHY=false

while [ $ATTEMPT -le $MAX_ATTEMPTS ]; do
    log "Attempt $ATTEMPT/$MAX_ATTEMPTS..."

    # 4.1 Backend check
    if [ "$BACKEND_HEALTHY" = false ]; then
        RAW=$(docker exec maranatha-nginx-router \
            curl -s -o /dev/null -w "%{http_code}" \
            --max-time 5 \
            "http://maranatha-api-$TARGET:8080/" 2>/dev/null || true)

        if [[ "$RAW" =~ ^[0-9]+$ ]] && { [ "$RAW" -eq 200 ] || [ "$RAW" -eq 401 ]; }; then
            log "  Backend  : HEALTHY (HTTP $RAW)"
            BACKEND_HEALTHY=true
        else
            log "  Backend  : waiting... (got '${RAW:-no response}')"
        fi
    fi

    # 4.2 Frontend check
    if [ "$FRONTEND_HEALTHY" = false ]; then
        RAW=$(docker exec maranatha-nginx-router \
            curl -s -o /dev/null -w "%{http_code}" \
            --max-time 5 \
            "http://maranatha-frontend-$TARGET:80/" 2>/dev/null || true)

        if [[ "$RAW" =~ ^[0-9]+$ ]] && [ "$RAW" -eq 200 ]; then
            log "  Frontend : HEALTHY (HTTP $RAW)"
            FRONTEND_HEALTHY=true
        else
            log "  Frontend : waiting... (got '${RAW:-no response}')"
        fi
    fi

    [ "$BACKEND_HEALTHY" = true ] && [ "$FRONTEND_HEALTHY" = true ] && break

    sleep 4
    ATTEMPT=$((ATTEMPT + 1))
done

if [ "$BACKEND_HEALTHY" = false ] || [ "$FRONTEND_HEALTHY" = false ]; then
    err "Health check failed after $MAX_ATTEMPTS attempts."
    err "Backend healthy: $BACKEND_HEALTHY | Frontend healthy: $FRONTEND_HEALTHY"
    rollback
fi

# Extra delay to ensure backend is fully started and settled after passing health check
log "Health check passed. Waiting 15 seconds for the services to settle..."
sleep 15

# 5. Switch traffic: update nginx.conf to point to the new color
log "Switching traffic from '$ACTIVE' to '$TARGET'..."
sed -i "s/maranatha-api-$ACTIVE/maranatha-api-$TARGET/g"           "$NGINX_CONF"
sed -i "s/maranatha-frontend-$ACTIVE/maranatha-frontend-$TARGET/g" "$NGINX_CONF"

# 6. Validate and reload Nginx (zero-downtime)
log "Validating new Nginx configuration..."
if ! docker exec maranatha-nginx-router nginx -t 2>/dev/null; then
    err "Nginx config validation failed after sed substitution."
    rollback
fi

log "Reloading Nginx..."
docker exec maranatha-nginx-router nginx -s reload

# Backup no longer needed — remove it
rm -f "$NGINX_CONF_BAK"

# 7. Stop the old environment (allow time for Nginx to drain connections)
log "Waiting for active connections to drain..."
sleep 5

log "Stopping old '$ACTIVE' containers..."
docker compose rm -sf --timeout 30 "backend-$ACTIVE" "frontend-$ACTIVE"

log "=== Blue-Green deploy completed successfully! Active color is now '$TARGET' ==="