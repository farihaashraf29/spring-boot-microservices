#!/usr/bin/env bash
# =============================================================================
# health-check.sh — post-deployment health check for the orders-service
#
# The kind of check run right after a deployment, and on a schedule (cron),
# to answer one question: "Is the service actually up and healthy?"
#
# Usage:
#   ./health-check.sh [base-url] [log-file]
#   ./health-check.sh http://localhost:8080 /var/log/orders-service/app.log
#
# Exit codes:  0 = healthy   1 = a check failed
# =============================================================================

set -u   # fail on unset variables; we handle other errors ourselves below

BASE_URL="${1:-http://localhost:8080}"
LOG_FILE="${2:-./orders-service.log}"
FAILURES=0

echo "=== Orders Service Health Check ==="
echo "Target : $BASE_URL"
echo "Time   : $(date '+%Y-%m-%d %H:%M:%S %Z')"
echo

# --- 1. Actuator health endpoint -------------------------------------------
# Spring Boot Actuator exposes /actuator/health. UP means the app started
# and its health indicators pass.
echo "[1] Actuator health endpoint"
HTTP_CODE=$(curl -s -o /tmp/orders-health.json -w "%{http_code}" \
    --max-time 10 "$BASE_URL/actuator/health" || echo "000")

if [ "$HTTP_CODE" = "200" ] && grep -q '"status":"UP"' /tmp/orders-health.json; then
    echo "    OK   - service reports UP (HTTP $HTTP_CODE)"
else
    echo "    FAIL - service not UP (HTTP $HTTP_CODE)"
    FAILURES=$((FAILURES + 1))
fi

# --- 2. A real API call ------------------------------------------------------
# Health UP is not enough: prove an actual endpoint answers.
echo "[2] Orders API responds"
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" \
    --max-time 10 "$BASE_URL/api/orders" || echo "000")

if [ "$HTTP_CODE" = "200" ]; then
    echo "    OK   - GET /api/orders returned 200"
else
    echo "    FAIL - GET /api/orders returned HTTP $HTTP_CODE"
    FAILURES=$((FAILURES + 1))
fi

# --- 3. Disk space -----------------------------------------------------------
# A full disk is one of the most common causes of a "mystery" outage.
echo "[3] Disk space"
DISK_USED=$(df -h / | awk 'NR==2 {print $5}' | tr -d '%')
echo "    Root filesystem is ${DISK_USED}% used"
if [ "$DISK_USED" -ge 90 ]; then
    echo "    FAIL - disk is 90% or more full"
    FAILURES=$((FAILURES + 1))
fi

# --- 4. Recent errors in the application log ---------------------------------
echo "[4] Recent errors in log (last 200 lines)"
if [ -f "$LOG_FILE" ]; then
    ERROR_COUNT=$(tail -n 200 "$LOG_FILE" | grep -c "ERROR" || true)
    echo "    Found $ERROR_COUNT ERROR line(s) in the last 200 log lines"
    if [ "$ERROR_COUNT" -gt 0 ]; then
        echo "    Last 5 errors:"
        grep "ERROR" "$LOG_FILE" | tail -n 5 | sed 's/^/      /'
    fi
else
    echo "    SKIP - log file not found: $LOG_FILE"
fi

# --- Summary -----------------------------------------------------------------
echo
if [ "$FAILURES" -eq 0 ]; then
    echo "RESULT: HEALTHY"
    exit 0
else
    echo "RESULT: UNHEALTHY ($FAILURES check(s) failed)"
    exit 1
fi
