# Non-Functional Requirements (NFR): pricing-orchestration

## 1. Correctness (primary quality attribute)
| ID | Requirement | Target |
|---|---|---|
| NFR-CR1 | No price violating a hard rule is ever published. | 100% blocked |
| NFR-CR2 | Every change is rule-evaluated before any state transition. | 100% coverage |
| NFR-CR3 | Failed propagation always reaches a terminal compensated state. | No stuck/partial states |

## 2. Performance
| ID | Requirement | Target |
|---|---|---|
| NFR-P1 | Rule evaluation + submission decision | p99 < 150 ms |
| NFR-P2 | Propagation to catalog (per change) | p99 < 2 s |
| NFR-P3 | Throughput | Scales to bulk seasonal repricing |

## 3. Scalability
| ID | Requirement |
|---|---|
| NFR-S1 | Handles bulk price events (e.g., seasonal/holiday repricing) via async propagation. |
| NFR-S2 | Stateless API scales horizontally; workflow state is persisted. |

## 4. Availability / reliability
| ID | Requirement | Target |
|---|---|---|
| NFR-A1 | Service availability | 99.95% |
| NFR-A2 | Durability of proposal/approval state | No lost approved changes |

## 5. Consistency
| ID | Requirement |
|---|---|
| NFR-C1 | Catalog reaches eventual consistency after publish, or compensates fully. |
| NFR-C2 | Proposal state transitions are atomic and auditable. |

## 6. Security and governance
| ID | Requirement |
|---|---|
| NFR-SEC1 | Only authorized roles can approve price changes (segregation of duties). |
| NFR-SEC2 | All transitions and approvals are audited. |
| NFR-SEC3 | AuthN/Z on all APIs. |

## 7. Observability
| ID | Requirement |
|---|---|
| NFR-O1 | Metrics: submissions, auto-approve rate, rejection rate, rollback rate, approval latency. |
| NFR-O2 | Canary SLO analysis on error rate and latency. |

## 8. Maintainability / portability
| ID | Requirement |
|---|---|
| NFR-M1 | Rules are pluggable without modifying the workflow (open/closed). |
| NFR-M2 | Cloud-agnostic container + relational DB; canary via standard rollout tooling. |
