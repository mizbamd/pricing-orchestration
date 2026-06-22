package io.reference.pricing.pricing.domain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProposalRepository extends JpaRepository<PriceChangeProposal, String> {
}
