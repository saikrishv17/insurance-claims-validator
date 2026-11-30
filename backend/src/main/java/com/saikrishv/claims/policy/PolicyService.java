package com.saikrishv.claims.policy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saikrishv.claims.claim.ClaimRepository;
import com.saikrishv.claims.claim.ClaimStatus;
import com.saikrishv.claims.web.BadRequestException;
import com.saikrishv.claims.web.ConflictException;
import com.saikrishv.claims.web.NotFoundException;

@Service
public class PolicyService {

    private final PolicyRepository policies;
    private final ClaimRepository claims;

    public PolicyService(PolicyRepository policies, ClaimRepository claims) {
        this.policies = policies;
        this.claims = claims;
    }

    @Transactional(readOnly = true)
    public List<PolicyResponse> list() {
        return policies.findAll(Sort.by("policyNumber")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PolicyResponse get(String policyNumber) {
        return policies.findByPolicyNumber(policyNumber)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Policy " + policyNumber + " not found"));
    }

    @Transactional
    public PolicyResponse create(PolicyRequest req) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new BadRequestException("End date must be on or after start date");
        }
        String number = req.policyNumber().trim().toUpperCase();
        if (policies.existsByPolicyNumber(number)) {
            throw new ConflictException("Policy " + number + " already exists");
        }
        Policy saved = policies.save(new Policy(number, req.holderName().trim(), req.startDate(),
                req.endDate(), req.coverageLimit(), true));
        return toResponse(saved);
    }

    private PolicyResponse toResponse(Policy p) {
        BigDecimal approved = claims.sumAmountByPolicyAndStatus(p.getId(), ClaimStatus.APPROVED);
        return PolicyResponse.from(p, Objects.requireNonNullElse(approved, BigDecimal.ZERO));
    }
}
