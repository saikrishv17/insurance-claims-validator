package com.saikrishv.claims.validation.rules;

import java.util.Optional;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.saikrishv.claims.claim.ClaimRepository;
import com.saikrishv.claims.claim.ClaimStatus;
import com.saikrishv.claims.validation.ClaimRule;
import com.saikrishv.claims.validation.ClaimSubmission;
import com.saikrishv.claims.validation.Finding;

@Component
@Order(6)
public class DuplicateClaimRule implements ClaimRule {

    private final ClaimRepository claims;

    public DuplicateClaimRule(ClaimRepository claims) {
        this.claims = claims;
    }

    @Override
    public Optional<Finding> check(ClaimSubmission s) {
        return claims.findFirstByPolicyIdAndServiceDateAndAmountAndStatusNot(
                        s.policy().getId(), s.serviceDate(), s.amount(), ClaimStatus.REJECTED)
                .map(existing -> Finding.warning("POSSIBLE_DUPLICATE",
                        "Matches claim #" + existing.getId() + " (same date and amount)"));
    }
}
