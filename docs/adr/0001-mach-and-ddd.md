# ADR-0001: MACH principles and Domain-Driven Design

- Status: Accepted
- Date: 2026-06-22

## Context
A pricing platform serves many channels (stores, web, app, partners) and many teams. A monolith
coupled to one channel cannot keep up.

## Decision
Adopt MACH: **M**icroservices (per bounded context), **A**PI-first (the REST API is the contract,
designed before implementation), **C**loud-native (containerized, canary-deployed), **H**eadless (no
bundled UI; any channel consumes the API). Structure the domain with DDD bounded contexts -- Pricing,
Catalog, Search -- each owning its model and data.

## Consequences
- Positive: independent scaling/deploy per context; channel-agnostic; clear ownership boundaries.
- Negative: distributed-systems complexity (eventual consistency, cross-context contracts) that the
  saga/choreography patterns (ADR-0003) exist to manage.
