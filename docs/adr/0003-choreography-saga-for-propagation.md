# ADR-0003: Choreography-based SAGA for cross-context propagation

- Status: Accepted
- Date: 2026-06-22

## Context
After a price publishes, multiple downstream contexts (catalog, search, possibly notifications) must
react. Routing all of this through the approval orchestrator would make it a god-service coupled to
every consumer.

## Decision
Use **choreography**: the Pricing context emits `PriceChangePublished`; each context subscribes and
reacts independently with no central coordinator. Failures are handled with a compensating event
(`PriceChangeRollbackRequested`) that the Pricing context consumes to roll the proposal back. This is
deliberately the opposite style from the orchestration SAGA in `payments-modernization-platform`, to show when
each is appropriate.

## When to use which (the takeaway)
- Orchestration: complex workflow, human steps, one owner needed (approval lifecycle).
- Choreography: many loosely-coupled consumers, team autonomy, high fan-out (propagation).

## Consequences
- Positive: loose coupling, independent team velocity, easy to add consumers.
- Negative: harder end-to-end visibility; compensation logic is distributed; needs good event
  observability and idempotent consumers.
