package com.saikrishv.claims.validation.rules;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.saikrishv.claims.validation.ClaimRule;
import com.saikrishv.claims.validation.ClaimSubmission;
import com.saikrishv.claims.validation.Finding;

@Component
@Order(7)
public class HighAmountRule implements ClaimRule {

    static final BigDecimal REVIEW_THRESHOLD = new BigDecimal("5000.00");

    @Override
    public Optional<Finding> check(ClaimSubmission s) {
        if (s.amount().compareTo(REVIEW_THRESHOLD) >= 0) {
            return Optional.of(Finding.warning("HIGH_AMOUNT",
                    "Claims of $" + REVIEW_THRESHOLD.toPlainString() + " or more need manual review"));
        }
        return Optional.empty();
    }
}
