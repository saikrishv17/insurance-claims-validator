package com.saikrishv.claims.validation;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.saikrishv.claims.claim.ClaimStatus;

@Component
public class ClaimValidator {

    private final List<ClaimRule> rules;

    public ClaimValidator(List<ClaimRule> rules) {
        this.rules = rules;
    }

    public List<Finding> validate(ClaimSubmission submission) {
        return rules.stream()
                .map(rule -> rule.check(submission))
                .flatMap(Optional::stream)
                .toList();
    }

    public static ClaimStatus decide(List<Finding> findings) {
        if (findings.stream().anyMatch(f -> f.getSeverity() == Severity.ERROR)) {
            return ClaimStatus.REJECTED;
        }
        if (findings.stream().anyMatch(f -> f.getSeverity() == Severity.WARNING)) {
            return ClaimStatus.NEEDS_REVIEW;
        }
        return ClaimStatus.APPROVED;
    }
}
