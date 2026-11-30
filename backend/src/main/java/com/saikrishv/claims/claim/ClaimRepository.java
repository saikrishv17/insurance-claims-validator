package com.saikrishv.claims.claim;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findAllByOrderBySubmittedAtDesc();

    List<Claim> findByStatusOrderBySubmittedAtDesc(ClaimStatus status);

    @Query("select coalesce(sum(c.amount), 0) from Claim c "
            + "where c.policy.id = :policyId and c.status = :status")
    BigDecimal sumAmountByPolicyAndStatus(@Param("policyId") Long policyId,
                                          @Param("status") ClaimStatus status);

    Optional<Claim> findFirstByPolicyIdAndServiceDateAndAmountAndStatusNot(
            Long policyId, LocalDate serviceDate, BigDecimal amount, ClaimStatus status);
}
