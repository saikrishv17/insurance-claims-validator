package com.saikrishv.claims.claim;

import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saikrishv.claims.policy.Policy;
import com.saikrishv.claims.policy.PolicyRepository;
import com.saikrishv.claims.validation.ClaimSubmission;
import com.saikrishv.claims.validation.ClaimValidator;
import com.saikrishv.claims.validation.Finding;
import com.saikrishv.claims.validation.rules.CoverageLimitRule;
import com.saikrishv.claims.web.BadRequestException;
import com.saikrishv.claims.web.ConflictException;
import com.saikrishv.claims.web.NotFoundException;

@Service
public class ClaimService {

    private final ClaimRepository claims;
    private final PolicyRepository policies;
    private final ClaimValidator validator;
    private final CoverageLimitRule coverageLimit;
    private final Clock clock;

    public ClaimService(ClaimRepository claims, PolicyRepository policies, ClaimValidator validator,
                        CoverageLimitRule coverageLimit, Clock clock) {
        this.claims = claims;
        this.policies = policies;
        this.validator = validator;
        this.coverageLimit = coverageLimit;
        this.clock = clock;
    }

    @Transactional
    public ClaimResponse submit(ClaimRequest req) {
        Policy policy = policies.findByPolicyNumber(req.policyNumber().trim().toUpperCase())
                .orElseThrow(() -> new BadRequestException("Unknown policy " + req.policyNumber()));

        var amount = req.amount().setScale(2, RoundingMode.HALF_UP);
        List<Finding> findings = validator.validate(new ClaimSubmission(policy, req.serviceDate(), amount));

        Claim claim = new Claim(policy, req.claimantName().trim(), req.serviceDate(), amount,
                req.description(), LocalDateTime.now(clock));
        claim.applyValidation(findings, ClaimValidator.decide(findings));
        return ClaimResponse.from(claims.save(claim));
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> list(ClaimStatus status) {
        List<Claim> found = status == null
                ? claims.findAllByOrderBySubmittedAtDesc()
                : claims.findByStatusOrderBySubmittedAtDesc(status);
        return found.stream().map(ClaimResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClaimResponse get(Long id) {
        return ClaimResponse.from(find(id));
    }

    @Transactional
    public ClaimResponse review(Long id, ReviewRequest req) {
        Claim claim = find(id);
        if (claim.getStatus() != ClaimStatus.NEEDS_REVIEW) {
            throw new ConflictException("Claim #" + id + " is " + claim.getStatus() + ", not awaiting review");
        }
        if (req.decision() == ClaimStatus.NEEDS_REVIEW) {
            throw new BadRequestException("Decision must be APPROVED or REJECTED");
        }
        if (req.decision() == ClaimStatus.APPROVED) {
            // coverage may have been used up since the claim was submitted
            coverageLimit.check(new ClaimSubmission(claim.getPolicy(), claim.getServiceDate(), claim.getAmount()))
                    .ifPresent(f -> {
                        throw new ConflictException(f.getMessage());
                    });
        }
        claim.review(req.decision(), req.note());
        return ClaimResponse.from(claim);
    }

    private Claim find(Long id) {
        return claims.findById(id).orElseThrow(() -> new NotFoundException("Claim #" + id + " not found"));
    }
}
