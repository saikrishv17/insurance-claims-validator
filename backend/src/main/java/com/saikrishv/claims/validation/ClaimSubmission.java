package com.saikrishv.claims.validation;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.saikrishv.claims.policy.Policy;

public record ClaimSubmission(Policy policy, LocalDate serviceDate, BigDecimal amount) {
}
