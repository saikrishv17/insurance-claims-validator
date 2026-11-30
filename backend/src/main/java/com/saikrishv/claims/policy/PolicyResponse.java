package com.saikrishv.claims.policy;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyResponse(
        Long id,
        String policyNumber,
        String holderName,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal coverageLimit,
        BigDecimal remainingCoverage,
        boolean active) {

    public static PolicyResponse from(Policy p, BigDecimal approvedTotal) {
        return new PolicyResponse(p.getId(), p.getPolicyNumber(), p.getHolderName(), p.getStartDate(),
                p.getEndDate(), p.getCoverageLimit(), p.getCoverageLimit().subtract(approvedTotal), p.isActive());
    }
}
