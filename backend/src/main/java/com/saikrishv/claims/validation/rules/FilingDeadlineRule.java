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
@Order(4)
public class FilingDeadlineRule implements ClaimRule {

    static final int FILING_WINDOW_DAYS = 365;

    private final Clock clock;

    public FilingDeadlineRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Optional<Finding> check(ClaimSubmission s) {
        LocalDate deadline = s.serviceDate().plusDays(FILING_WINDOW_DAYS);
        if (LocalDate.now(clock).isAfter(deadline)) {
            return Optional.of(Finding.error("FILING_DEADLINE",
                    "Claims must be filed within " + FILING_WINDOW_DAYS + " days of service"));
        }
        return Optional.empty();
    }
}
