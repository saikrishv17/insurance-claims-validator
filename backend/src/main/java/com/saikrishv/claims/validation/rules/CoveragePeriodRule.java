package com.saikrishv.claims.validation.rules;

import java.util.Optional;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.saikrishv.claims.validation.ClaimRule;
import com.saikrishv.claims.validation.ClaimSubmission;
import com.saikrishv.claims.validation.Finding;

@Component
@Order(2)
public class CoveragePeriodRule implements ClaimRule {

    @Override
    public Optional<Finding> check(ClaimSubmission s) {
        if (s.policy().covers(s.serviceDate())) {
            return Optional.empty();
        }
        return Optional.of(Finding.error("OUTSIDE_COVERAGE",
                "Service date is outside the coverage period " + s.policy().getStartDate()
                        + " to " + s.policy().getEndDate()));
    }
}
