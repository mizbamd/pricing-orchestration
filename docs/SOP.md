# Standard Operating Procedure (SOP): pricing-orchestration

Operational runbook for the price-change platform. Audience: platform / merchandising ops.

## 1. Service
| Component | Detail |
|---|---|
| pricing-orchestration | Spring Boot service, port 8083, `/actuator/health` |
| API | `POST /api/price-changes` (submit), approval + query endpoints |

## 2. Bring-up
1. `mvn spring-boot:run` (or `docker compose up --build`).
2. Confirm `/actuator/health` is UP.
3. Smoke test with `./scripts/demo.sh`: submit a compliant change (auto-publish), a below-floor change
   (rejected), and a large increase (pending approval).

## 3. Price-change lifecycle (operational view)
1. Proposal submitted -> rules engine evaluates.
2. Hard violation -> `REJECTED` (no publish).
3. Threshold breach -> `PENDING_APPROVAL` (await human).
4. Compliant -> `APPROVED` -> `PUBLISHED` -> choreography propagates to catalog.
5. Propagation failure -> compensation -> `ROLLED_BACK`.

## 4. Approval handling
- Pending proposals appear in the approval queue. An authorized approver approves/rejects.
- Approved proposals publish and begin propagation; rejected proposals stop.

## 5. Rules administration
- Rules (`min-margin`, `max-increase`, `competitive`) are pluggable. Adding/adjusting a rule is a
  controlled change: update config/code, add a test, record an ADR.
- Validate new rules against historical changes in a non-prod environment before enabling.

## 6. Incident response
| Symptom | First action | Remediation |
|---|---|---|
| Wrong price published | Check proposal status + rule outcome | Issue corrective change; review rule gap |
| Proposals stuck PENDING | Check approval queue/approvers | Escalate approval; verify notifications |
| Catalog out of sync | Inspect choreography/compensation events | Confirm rollback fired; replay propagation if needed |
| Bad release | Canary analysis | Auto-rollback; manual abort via Argo Rollouts |

## 7. Rollback
- **Business**: a failed propagation auto-compensates to `ROLLED_BACK`.
- **Deployment**: canary auto-aborts on SLO breach (see `deploy/k8s/canary/`).

## 8. Change management
Rule and workflow changes are versioned and recorded as ADRs; each requires a passing test that proves
the resulting decision (reject / pending / publish / rollback).
