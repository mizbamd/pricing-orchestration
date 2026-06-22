#!/usr/bin/env bash
# Demo against a running pricing-orchestration (docker compose up --build).
set -euo pipefail
BASE="${BASE:-http://localhost:8083}"
say() { printf "\n\033[1;35m== %s ==\033[0m\n" "$1"; }

say "1. Clean change (auto-approves, publishes, choreography updates catalog)"
curl -s -X POST "$BASE/api/price-changes" -H 'Content-Type: application/json' -d '{
  "sku": "SKU-OK", "currentPrice": 10.00, "proposedPrice": 11.00, "unitCost": 5.00, "competitorPrice": 10.50
}' | jq '{id, status}'

say "2. Below-margin change (HARD violation -> rejected)"
curl -s -X POST "$BASE/api/price-changes" -H 'Content-Type: application/json' -d '{
  "sku": "SKU-THIN", "currentPrice": 10.00, "proposedPrice": 5.10, "unitCost": 5.00
}' | jq '{status, violations}'

say "3. Large increase (SOFT violation -> PENDING_APPROVAL); capture id and approve it"
ID=$(curl -s -X POST "$BASE/api/price-changes" -H 'Content-Type: application/json' -d '{
  "sku": "SKU-JUMP", "currentPrice": 10.00, "proposedPrice": 13.00, "unitCost": 4.00
}' | jq -r .id)
curl -s -X POST "$BASE/api/price-changes/$ID/approve?approver=merch-manager" | jq '{status, decidedBy}'

say "4. Downstream failure (SKU-FAIL -> choreographed compensation -> ROLLED_BACK)"
curl -s -X POST "$BASE/api/price-changes" -H 'Content-Type: application/json' -d '{
  "sku": "SKU-FAIL", "currentPrice": 10.00, "proposedPrice": 11.00, "unitCost": 5.00
}' | jq '{status}'

say "Done."
