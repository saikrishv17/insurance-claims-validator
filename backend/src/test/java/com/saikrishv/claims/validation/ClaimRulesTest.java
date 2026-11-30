package com.saikrishv.claims.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.saikrishv.claims.claim.Claim;
import com.saikrishv.claims.claim.ClaimRepository;
import com.saikrishv.claims.claim.ClaimStatus;
import com.saikrishv.claims.policy.Policy;
import com.saikrishv.claims.validation.rules.CoverageLimitRule;
import com.saikrishv.claims.validation.rules.CoveragePeriodRule;
import com.saikrishv.claims.validation.rules.DuplicateClaimRule;
import com.saikrishv.claims.validation.rules.FilingDeadlineRule;
import com.saikrishv.claims.validation.rules.FutureServiceDateRule;
import com.saikrishv.claims.validation.rules.HighAmountRule;
import com.saikrishv.claims.validation.rules.PolicyActiveRule;

class ClaimRulesTest {

    static final LocalDate TODAY = LocalDate.of(2026, 6, 1);
    static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    final Policy policy = new Policy("POL-1", "Test Holder",
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), new BigDecimal("10000.00"), true);

    static ClaimSubmission submission(Policy p, LocalDate date, String amount) {
        return new ClaimSubmission(p, date, new BigDecimal(amount));
    }

    @Test
    void inactivePolicyIsAnError() {
        Policy inactive = new Policy("POL-2", "X", TODAY, TODAY, BigDecimal.TEN, false);
        assertThat(new PolicyActiveRule().check(submission(inactive, TODAY, "1")))
                .hasValueSatisfying(f -> assertThat(f.getRule()).isEqualTo("POLICY_INACTIVE"));
        assertThat(new PolicyActiveRule().check(submission(policy, TODAY, "1"))).isEmpty();
    }

    @Test
    void serviceDateMustBeInsideCoveragePeriod() {
        CoveragePeriodRule rule = new CoveragePeriodRule();
        assertThat(rule.check(submission(policy, LocalDate.of(2026, 1, 1), "1"))).isEmpty();
        assertThat(rule.check(submission(policy, LocalDate.of(2026, 12, 31), "1"))).isEmpty();
        assertThat(rule.check(submission(policy, LocalDate.of(2025, 12, 31), "1"))).isPresent();
    }

    @Test
    void futureServiceDateIsAnError() {
        FutureServiceDateRule rule = new FutureServiceDateRule(CLOCK);
        assertThat(rule.check(submission(policy, TODAY, "1"))).isEmpty();
        assertThat(rule.check(submission(policy, TODAY.plusDays(1), "1"))).isPresent();
    }

    @Test
    void claimsMustBeFiledWithinAYear() {
        FilingDeadlineRule rule = new FilingDeadlineRule(CLOCK);
        assertThat(rule.check(submission(policy, TODAY.minusDays(365), "1"))).isEmpty();
        assertThat(rule.check(submission(policy, TODAY.minusDays(366), "1"))).isPresent();
    }

    @Test
    void amountCannotExceedRemainingCoverage() {
        ClaimRepository repo = mock(ClaimRepository.class);
        when(repo.sumAmountByPolicyAndStatus(any(), any())).thenReturn(new BigDecimal("9000.00"));
        CoverageLimitRule rule = new CoverageLimitRule(repo);

        assertThat(rule.check(submission(policy, TODAY, "1000.00"))).isEmpty();
        assertThat(rule.check(submission(policy, TODAY, "1000.01")))
                .hasValueSatisfying(f -> assertThat(f.getMessage()).contains("$1000.00"));
    }

    @Test
    void matchingClaimIsFlaggedAsPossibleDuplicate() {
        ClaimRepository repo = mock(ClaimRepository.class);
        Claim existing = mock(Claim.class);
        when(existing.getId()).thenReturn(42L);
        when(repo.findFirstByPolicyIdAndServiceDateAndAmountAndStatusNot(any(), any(), any(), any()))
                .thenReturn(Optional.of(existing));

        assertThat(new DuplicateClaimRule(repo).check(submission(policy, TODAY, "100")))
                .hasValueSatisfying(f -> {
                    assertThat(f.getSeverity()).isEqualTo(Severity.WARNING);
                    assertThat(f.getMessage()).contains("#42");
                });
    }

    @Test
    void noDuplicateWhenNothingMatches() {
        ClaimRepository repo = mock(ClaimRepository.class);
        when(repo.findFirstByPolicyIdAndServiceDateAndAmountAndStatusNot(any(), any(), any(),
                any(ClaimStatus.class))).thenReturn(Optional.empty());
        assertThat(new DuplicateClaimRule(repo).check(submission(policy, TODAY, "100"))).isEmpty();
    }

    @Test
    void largeClaimsNeedReview() {
        HighAmountRule rule = new HighAmountRule();
        assertThat(rule.check(submission(policy, TODAY, "4999.99"))).isEmpty();
        assertThat(rule.check(submission(policy, TODAY, "5000.00")))
                .hasValueSatisfying(f -> assertThat(f.getSeverity()).isEqualTo(Severity.WARNING));
    }
}
