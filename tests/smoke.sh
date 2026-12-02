#!/usr/bin/env bash
# smoke.sh — End-to-end smoke tests against a running instance.
# Usage: BASE_URL=http://localhost:8080 bash tests/smoke.sh
#
# Requires: curl, jq
# Exit code: 0 = all passed, 1 = at least one failure.

set -euo pipefail

BASE="${BASE_URL:-http://localhost:8080}"
PASS=0
FAIL=0

check() {
    local label="$1" expected="$2" actual="$3"
    if [ "$actual" = "$expected" ]; then
        echo "  PASS  $label"
        PASS=$((PASS + 1))
    else
        echo "  FAIL  $label (expected=$expected, got=$actual)"
        FAIL=$((FAIL + 1))
    fi
}

echo "=== Smoke tests against $BASE ==="

# ── Health ────────────────────────────────────────────────────────────────────
echo ""
echo "--- Health ---"
STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/health")
check "GET /health → 200" "200" "$STATUS"

BODY=$(curl -s "$BASE/health")
check "GET /health body.status = UP" "UP" "$(echo "$BODY" | jq -r '.status')"

# ── Auth ──────────────────────────────────────────────────────────────────────
echo ""
echo "--- Auth ---"

# Unauthenticated GET should return 401
STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/api/v1/students")
check "GET /api/v1/students (no token) → 401" "401" "$STATUS"

# Valid login returns a token
AUTH_RESP=$(curl -s -X POST "$BASE/api/v1/auth/token" \
    -H "Content-Type: application/json" \
    -d '{"username":"demo","password":"demo-password"}')
TOKEN=$(echo "$AUTH_RESP" | jq -r '.token // empty')
check "POST /api/v1/auth/token returns token" "true" "$([ -n "$TOKEN" ] && echo true || echo false)"

# Bad credentials → 401
BAD=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE/api/v1/auth/token" \
    -H "Content-Type: application/json" \
    -d '{"username":"demo","password":"wrong"}')
check "POST /api/v1/auth/token (bad creds) → 401" "401" "$BAD"

# ── Students ──────────────────────────────────────────────────────────────────
echo ""
echo "--- Students (cursor pagination) ---"
RESP=$(curl -s "$BASE/api/v1/students?limit=5" -H "Authorization: Bearer $TOKEN")
check "GET /api/v1/students?limit=5 → has 'data'" \
    "true" "$(echo "$RESP" | jq 'has("data")')"
check "GET /api/v1/students data is array" \
    "true" "$(echo "$RESP" | jq '.data | type == "array"')"
check "GET /api/v1/students has 'has_more' field" \
    "true" "$(echo "$RESP" | jq 'has("has_more")')"

# ── Courses ───────────────────────────────────────────────────────────────────
echo ""
echo "--- Courses ---"
RESP=$(curl -s "$BASE/api/v1/courses" -H "Authorization: Bearer $TOKEN")
check "GET /api/v1/courses → has 'data'" "true" "$(echo "$RESP" | jq 'has("data")')"

# ── Locations / GeoJSON ───────────────────────────────────────────────────────
echo ""
echo "--- Locations (GeoJSON) ---"
RESP=$(curl -s "$BASE/api/v1/locations/nearby?latitude=40.7128&longitude=-74.0060&radius_km=50" \
    -H "Authorization: Bearer $TOKEN")
check "GET /locations/nearby type = FeatureCollection" \
    "FeatureCollection" "$(echo "$RESP" | jq -r '.type')"
check "GET /locations/nearby has features" \
    "true" "$(echo "$RESP" | jq 'has("features")')"

# ── Rate-limit headers ────────────────────────────────────────────────────────
echo ""
echo "--- Rate-limit headers ---"
HEADERS=$(curl -sI "$BASE/api/v1/students" -H "Authorization: Bearer $TOKEN")
check "RateLimit-Limit header present" \
    "true" "$(echo "$HEADERS" | grep -qi 'ratelimit-limit' && echo true || echo false)"
check "RateLimit-Remaining header present" \
    "true" "$(echo "$HEADERS" | grep -qi 'ratelimit-remaining' && echo true || echo false)"

# ── GraphQL endpoint reachable ────────────────────────────────────────────────
echo ""
echo "--- GraphQL ---"
GQLSTATUS=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE/graphql" \
    -H "Content-Type: application/json" \
    -d '{"query":"{ students(limit:1) { count } }"}')
check "POST /graphql → 200" "200" "$GQLSTATUS"

GET_GRAPHQL=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/graphql")
check "GET /graphql → 302 or 200 (not 405)" \
    "true" "$([ "$GET_GRAPHQL" = "302" ] || [ "$GET_GRAPHQL" = "200" ] || [ "$GET_GRAPHQL" = "301" ] && echo true || echo false)"

# ── Summary ───────────────────────────────────────────────────────────────────
echo ""
echo "=== Results: $PASS passed, $FAIL failed ==="
[ "$FAIL" -eq 0 ]
