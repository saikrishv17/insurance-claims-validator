package com.saikrishv.claims.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.saikrishv.claims.claim.ClaimStatus;
import com.saikrishv.claims.policy.Policy;

class ClaimValidatorTest {

    final ClaimSubmission submission = new ClaimSubmission(
            new Policy("P", "H", LocalDate.MIN, LocalDate.MAX, BigDecimal.TEN, true),
            LocalDate.of(2026, 1, 1), BigDecimal.ONE);

    @Test
    void collectsFindingsFromEveryRule() {
        ClaimValidator validator = new ClaimValidator(List.of(
                s -> Optional.of(Finding.warning("A", "a")),
                s -> Optional.empty(),
                s -> Optional.of(Finding.error("B", "b"))));

        assertThat(validator.validate(submission))
                .extracting(Finding::getRule)
                .containsExactly("A", "B");
    }

    @Test
    void decideUsesTheMostSevereFinding() {
        assertThat(ClaimValidator.decide(List.of())).isEqualTo(ClaimStatus.APPROVED);
        assertThat(ClaimValidator.decide(List.of(Finding.warning("A", "a"))))
                .isEqualTo(ClaimStatus.NEEDS_REVIEW);
        assertThat(ClaimValidator.decide(List.of(Finding.warning("A", "a"), Finding.error("B", "b"))))
                .isEqualTo(ClaimStatus.REJECTED);
    }
}
