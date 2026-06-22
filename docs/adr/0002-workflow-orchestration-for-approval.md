# ADR-0002: Workflow orchestration for the approval lifecycle

- Status: Accepted
- Date: 2026-06-22

## Context
A price change must be evaluated against rules and, when risky, approved by a human before it
publishes. This is a stateful, potentially long-running process with branching and timeouts.

## Decision
Model the lifecycle as an explicit orchestration (a state machine in `PriceApprovalWorkflow`). In
production this is a Camunda BPMN process or a Temporal workflow: a single authoritative owner of the
sequence submit -> evaluate -> [auto-approve | pending-approval | reject] -> publish, with the human
approval as a wait state.

## Consequences
- Positive: one place to reason about state, timeouts, escalations, and audit; easy to visualize.
- Negative: the workflow engine is a critical dependency; avoid putting cross-context side effects in
  the orchestrator (those are choreographed instead -- see ADR-0003).
