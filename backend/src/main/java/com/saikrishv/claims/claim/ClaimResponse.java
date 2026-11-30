package com.saikrishv.claims.claim;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.saikrishv.claims.validation.Finding;
import com.saikrishv.claims.validation.Severity;

public record ClaimResponse(
        Long id,
        String policyNumber,
        String claimantName,
        LocalDate serviceDate,
        BigDecimal amount,
        String description,
        ClaimStatus status,
        LocalDateTime submittedAt,
        String reviewerNote,
        List<FindingResponse> findings) {

    public record FindingResponse(String rule, Severity severity, String message) {

        static FindingResponse from(Finding f) {
            return new FindingResponse(f.getRule(), f.getSeverity(), f.getMessage());
        }
    }

    public static ClaimResponse from(Claim c) {
        return new ClaimResponse(c.getId(), c.getPolicy().getPolicyNumber(), c.getClaimantName(),
                c.getServiceDate(), c.getAmount(), c.getDescription(), c.getStatus(), c.getSubmittedAt(),
                c.getReviewerNote(), c.getFindings().stream().map(FindingResponse::from).toList());
    }
}
