package io.reference.pricing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Pricing platform built on MACH principles (Microservices, API-first, Cloud-native, Headless) and
 * Domain-Driven Design. Two coordination styles are demonstrated on purpose:
 *  - ORCHESTRATION for the price-change approval lifecycle (an explicit state machine, the
 *    Camunda/Temporal-style workflow), and
 *  - CHOREOGRAPHY for the cross-context reaction after publish (catalog + search react to events
 *    with no central coordinator), including a compensating rollback.
 * This contrasts with the orchestration-only SAGA in the payments-modernization-platform repo.
 */
@SpringBootApplication
public class PricingPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(PricingPlatformApplication.class, args);
    }
}
