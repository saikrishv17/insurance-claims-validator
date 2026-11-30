package com.saikrishv.claims.validation.rules;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.saikrishv.claims.validation.ClaimRule;
import com.saikrishv.claims.validation.ClaimSubmission;
import com.saikrishv.claims.validation.Finding;

@Component
@Order(3)
public class FutureServiceDateRule implements ClaimRule {

    private final Clock clock;

    public FutureServiceDateRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Optional<Finding> check(ClaimSubmission s) {
        if (s.serviceDate().isAfter(LocalDate.now(clock))) {
            return Optional.of(Finding.error("FUTURE_SERVICE_DATE", "Service date is in the future"));
        }
        return Optional.empty();
    }
}
