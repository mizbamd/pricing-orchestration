# Business Requirements Document (BRD): pricing-orchestration

| Field | Value |
|---|---|
| Document | Business Requirements Document |
| Product | pricing-orchestration (price-change governance + propagation) |
| Version | 1.0 |
| Status | Baselined |
| Owner | Merchandising / Pricing Platform |

## 1. Purpose
Define business requirements for a governed price-change platform that validates proposed prices
against business rules, routes them through an approval workflow, and propagates approved changes to
downstream systems with rollback on failure.

## 2. Background and problem statement
Price changes are high-stakes: an unguarded change can sell below cost, breach pricing policy, or
desynchronize the catalog. The business needs every change validated, the risky ones approved by a
human, and propagation that is consistent and reversible across distributed systems.

## 3. Business objectives
| ID | Objective | Measure of success |
|---|---|---|
| OBJ-1 | Prevent margin-destroying prices | 0 below-floor prices published |
| OBJ-2 | Enforce pricing policy consistently | 100% of changes evaluated by the rules engine |
| OBJ-3 | Keep low-risk changes fast | Compliant changes auto-approve and publish |
| OBJ-4 | Keep distributed catalog consistent | Failed propagation auto-rolls back |
| OBJ-5 | Roll out safely | Canary release with auto-rollback |

## 4. Scope
### In scope
- Price-change proposal aggregate (DDD) and lifecycle.
- Pluggable rules engine (min-margin, max-increase, competitive checks).
- Approval workflow orchestration (auto-approve vs. human approval).
- Choreographed propagation to catalog with compensation (rollback).

### Out of scope
- Price optimization / elasticity modeling (upstream input).
- Promotions engine and channel rendering (downstream consumers).

## 5. Stakeholders
| Stakeholder | Interest |
|---|---|
| Merchandising / Category managers | Fast, correct price changes |
| Finance | Margin protection, policy compliance |
| Pricing governance | Approval controls, audit |
| Platform engineering | Consistency, operability, safe rollout |

## 6. Business requirements
| ID | Requirement | Priority |
|---|---|---|
| BR-1 | Every proposed price shall be validated against the active rule set. | Must |
| BR-2 | A hard rule violation shall block the change (rejected). | Must |
| BR-3 | A soft/threshold breach shall route to human approval. | Must |
| BR-4 | Compliant changes shall auto-approve and publish. | Must |
| BR-5 | A failed downstream update shall trigger compensation (rollback) automatically. | Must |
| BR-6 | Rules shall be addable/removable without changing the workflow. | Should |
| BR-7 | Rollouts shall be canaried and auto-rolled-back on SLO breach. | Should |

## 7. Assumptions and constraints
- Cost and competitive inputs are supplied by upstream systems.
- Propagation targets are eventually consistent and support compensating updates.

## 8. Risks
| Risk | Mitigation |
|---|---|
| Partial propagation | Choreography SAGA with compensation |
| Rule gaps | Pluggable rules + tests; governance review |
| Approval bottleneck | Auto-approve compliant changes; gate only risky ones |
