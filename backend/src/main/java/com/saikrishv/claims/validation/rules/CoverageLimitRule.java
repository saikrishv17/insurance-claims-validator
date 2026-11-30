package com.saikrishv.claims.validation.rules;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.saikrishv.claims.claim.ClaimRepository;
import com.saikrishv.claims.claim.ClaimStatus;
import com.saikrishv.claims.validation.ClaimRule;
import com.saikrishv.claims.validation.ClaimSubmission;
import com.saikrishv.claims.validation.Finding;

@Component
@Order(5)
public class CoverageLimitRule implements ClaimRule {

    private final ClaimRepository claims;

    public CoverageLimitRule(ClaimRepository claims) {
        this.claims = claims;
    }

    @Override
    public Optional<Finding> check(ClaimSubmission s) {
        BigDecimal approved = Objects.requireNonNullElse(
                claims.sumAmountByPolicyAndStatus(s.policy().getId(), ClaimStatus.APPROVED), BigDecimal.ZERO);
        BigDecimal remaining = s.policy().getCoverageLimit().subtract(approved);
        if (s.amount().compareTo(remaining) > 0) {
            return Optional.of(Finding.error("COVERAGE_LIMIT",
                    "Amount exceeds remaining coverage of $" + remaining.toPlainString()));
        }
        return Optional.empty();
    }
}
