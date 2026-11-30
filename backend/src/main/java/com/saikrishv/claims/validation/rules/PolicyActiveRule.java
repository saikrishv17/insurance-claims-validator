package com.saikrishv.claims.validation.rules;

import java.util.Optional;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.saikrishv.claims.validation.ClaimRule;
import com.saikrishv.claims.validation.ClaimSubmission;
import com.saikrishv.claims.validation.Finding;

@Component
@Order(1)
public class PolicyActiveRule implements ClaimRule {

    @Override
    public Optional<Finding> check(ClaimSubmission s) {
        if (s.policy().isActive()) {
            return Optional.empty();
        }
        return Optional.of(Finding.error("POLICY_INACTIVE", "Policy is not active"));
    }
}
