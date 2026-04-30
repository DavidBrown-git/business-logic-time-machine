package com.modern.credit.service;

import com.modern.credit.config.CreditRulesConfig;
import com.modern.credit.model.ApprovalDecision;
import com.modern.credit.model.LoanApplication;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Credit Approval Service
 * Clean architecture with:
 * - Dependency injection
 * - Externalized configuration
 * - Proper logging
 * - Separation of concerns
 * - Testable design
 */
@ApplicationScoped
public class CreditApprovalService {
    
    private static final Logger LOG = Logger.getLogger(CreditApprovalService.class);
    
    @Inject
    CreditRulesConfig rulesConfig;
    
    @Inject
    RiskScoringService riskScoringService;
    
    @Inject
    InterestRateService interestRateService;
    
    /**
     * Evaluate loan application
     * Returns approval decision with detailed reasoning
     */
    public ApprovalDecision evaluateApplication(LoanApplication application) {
        LOG.infof("Evaluating application for applicant: %s", application.applicantId());
        
        List<String> rejectionReasons = new ArrayList<>();
        
        // Rule 1: Credit Score Check
        if (application.creditScore() < rulesConfig.minCreditScore()) {
            rejectionReasons.add(String.format(
                "Credit score %d is below minimum threshold of %d",
                application.creditScore(), rulesConfig.minCreditScore()
            ));
        }
        
        // Rule 2: Income Check
        if (application.annualIncome().compareTo(rulesConfig.minAnnualIncome()) < 0) {
            rejectionReasons.add(String.format(
                "Annual income $%s is below minimum of $%s",
                application.annualIncome(), rulesConfig.minAnnualIncome()
            ));
        }
        
        // Rule 3: Debt-to-Income Ratio
        BigDecimal dti = application.calculateDTI();
        if (dti.compareTo(rulesConfig.maxDebtToIncomeRatio()) > 0) {
            rejectionReasons.add(String.format(
                "Debt-to-income ratio %.2f%% exceeds maximum of %.2f%%",
                dti.multiply(BigDecimal.valueOf(100)),
                rulesConfig.maxDebtToIncomeRatio().multiply(BigDecimal.valueOf(100))
            ));
        }
        
        // Rule 4: Employment Duration
        if (application.employmentMonths() < rulesConfig.minEmploymentMonths()) {
            rejectionReasons.add(String.format(
                "Employment duration %d months is below minimum of %d months",
                application.employmentMonths(), rulesConfig.minEmploymentMonths()
            ));
        }
        
        // Rule 5-6: Self-Employed Additional Checks
        if (application.isSelfEmployed()) {
            if (application.creditScore() < rulesConfig.selfEmployed().minCreditScore()) {
                rejectionReasons.add(String.format(
                    "Self-employed applicants require credit score of at least %d",
                    rulesConfig.selfEmployed().minCreditScore()
                ));
            }
            if (application.employmentMonths() < rulesConfig.selfEmployed().minEmploymentMonths()) {
                rejectionReasons.add(String.format(
                    "Self-employed applicants require %d months of business operation",
                    rulesConfig.selfEmployed().minEmploymentMonths()
                ));
            }
        }
        
        // Rule 7: Loan-to-Value Ratio
        BigDecimal ltv = application.calculateLTV();
        if (ltv.compareTo(rulesConfig.maxLoanToValueRatio()) > 0) {
            rejectionReasons.add(String.format(
                "Loan-to-value ratio %.2f%% exceeds maximum of %.2f%%",
                ltv.multiply(BigDecimal.valueOf(100)),
                rulesConfig.maxLoanToValueRatio().multiply(BigDecimal.valueOf(100))
            ));
        }
        
        // Rule 8: Bankruptcy Check
        if (application.hasBankruptcy() && 
            application.bankruptcyYears() < rulesConfig.bankruptcyWaitingYears()) {
            rejectionReasons.add(String.format(
                "Bankruptcy must be at least %d years ago (current: %d years)",
                rulesConfig.bankruptcyWaitingYears(), application.bankruptcyYears()
            ));
        }
        
        // Rule 9: Foreclosure Check
        if (application.hasForeclosure() && !rulesConfig.allowForeclosure()) {
            rejectionReasons.add("Previous foreclosure on record");
        }
        
        // Rule 10: Late Payments Check
        if (application.latePayments() > rulesConfig.maxLatePayments()) {
            rejectionReasons.add(String.format(
                "Late payments (%d) exceed maximum allowed (%d)",
                application.latePayments(), rulesConfig.maxLatePayments()
            ));
        }
        
        // Rule 11-12: High-Value Loan Additional Checks
        if (application.isHighValueLoan(rulesConfig.highValue().threshold())) {
            if (application.creditScore() < rulesConfig.highValue().minCreditScore()) {
                rejectionReasons.add(String.format(
                    "High-value loans require credit score of at least %d",
                    rulesConfig.highValue().minCreditScore()
                ));
            }
            if (dti.compareTo(rulesConfig.highValue().maxDebtToIncomeRatio()) > 0) {
                rejectionReasons.add(String.format(
                    "High-value loans require DTI below %.2f%%",
                    rulesConfig.highValue().maxDebtToIncomeRatio().multiply(BigDecimal.valueOf(100))
                ));
            }
        }
        
        // If any rejection reasons, return rejected decision
        if (!rejectionReasons.isEmpty()) {
            LOG.infof("Application rejected for applicant %s: %s", 
                     application.applicantId(), rejectionReasons);
            return ApprovalDecision.rejected(application.applicantId(), rejectionReasons);
        }
        
        // Calculate risk score and interest rate
        Integer riskScore = riskScoringService.calculateRiskScore(application);
        String riskCategory = riskScoringService.getRiskCategory(riskScore);
        BigDecimal interestRate = interestRateService.calculateInterestRate(application);
        
        LOG.infof("Application approved for applicant %s at %.2f%% interest rate", 
                 application.applicantId(), interestRate);
        
        return ApprovalDecision.approved(
            application.applicantId(),
            application.loanAmount(),
            interestRate,
            riskScore,
            riskCategory
        );
    }
}

// Made with Bob
