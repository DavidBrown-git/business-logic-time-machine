package com.modern.credit.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Approval Decision Response DTO
 * Immutable response object with all decision details
 */
public record ApprovalDecision(
    String applicantId,
    DecisionStatus status,
    String message,
    BigDecimal interestRate,
    BigDecimal loanAmount,
    Integer riskScore,
    String riskCategory,
    List<String> reasons,
    Instant timestamp
) {
    
    public enum DecisionStatus {
        APPROVED,
        REJECTED,
        PENDING_REVIEW
    }
    
    /**
     * Create approved decision
     */
    public static ApprovalDecision approved(
            String applicantId,
            BigDecimal loanAmount,
            BigDecimal interestRate,
            Integer riskScore,
            String riskCategory) {
        return new ApprovalDecision(
            applicantId,
            DecisionStatus.APPROVED,
            String.format("Loan approved at %.2f%% interest rate", interestRate),
            interestRate,
            loanAmount,
            riskScore,
            riskCategory,
            List.of("All criteria met"),
            Instant.now()
        );
    }
    
    /**
     * Create rejected decision
     */
    public static ApprovalDecision rejected(
            String applicantId,
            List<String> reasons) {
        return new ApprovalDecision(
            applicantId,
            DecisionStatus.REJECTED,
            "Loan application rejected",
            null,
            null,
            null,
            null,
            reasons,
            Instant.now()
        );
    }
}

// Made with Bob
