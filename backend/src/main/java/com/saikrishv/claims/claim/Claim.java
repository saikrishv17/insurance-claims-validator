package com.saikrishv.claims.claim;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.saikrishv.claims.policy.Policy;
import com.saikrishv.claims.validation.Finding;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @Column(name = "claimant_name", nullable = false, length = 120)
    private String claimantName;

    @Column(name = "service_date", nullable = false)
    private LocalDate serviceDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimStatus status;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "reviewer_note", length = 500)
    private String reviewerNote;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "claim_findings", joinColumns = @JoinColumn(name = "claim_id"))
    private List<Finding> findings = new ArrayList<>();

    protected Claim() {
    }

    public Claim(Policy policy, String claimantName, LocalDate serviceDate, BigDecimal amount,
                 String description, LocalDateTime submittedAt) {
        this.policy = policy;
        this.claimantName = claimantName;
        this.serviceDate = serviceDate;
        this.amount = amount;
        this.description = description;
        this.submittedAt = submittedAt;
    }

    public void applyValidation(List<Finding> results, ClaimStatus decided) {
        findings.clear();
        findings.addAll(results);
        status = decided;
    }

    public void review(ClaimStatus decision, String note) {
        status = decision;
        reviewerNote = note;
    }

    public Long getId() {
        return id;
    }

    public Policy getPolicy() {
        return policy;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public String getReviewerNote() {
        return reviewerNote;
    }

    public List<Finding> getFindings() {
        return findings;
    }
}
