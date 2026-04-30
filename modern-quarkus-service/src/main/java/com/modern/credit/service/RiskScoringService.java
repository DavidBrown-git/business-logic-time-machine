package com.modern.credit.service;

import com.modern.credit.model.LoanApplication;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;

/**
 * Risk Scoring Service
 * Separated concern for risk calculation
 * Easy to test and modify independently
 */
@ApplicationScoped
public class RiskScoringService {
    
    /**
     * Calculate risk score (0-100, higher = more risky)
     */
    public Integer calculateRiskScore(LoanApplication application) {
        int riskScore = 0;
        
        // Credit score impact
        riskScore += calculateCreditScoreRisk(application.creditScore());
        
        // DTI impact
        riskScore += calculateDTIRisk(application.calculateDTI());
        
        // Employment stability impact
        riskScore += calculateEmploymentRisk(application.employmentMonths());
        
        // Employment type impact
        riskScore += calculateEmploymentTypeRisk(application.employmentType());
        
        // Credit history impact
        if (application.hasBankruptcy()) {
            riskScore += 20;
        }
        if (application.hasForeclosure()) {
            riskScore += 25;
        }
        
        // Late payments impact
        riskScore += calculateLatePaymentRisk(application.latePayments());
        
        return Math.min(riskScore, 100); // Cap at 100
    }
    
    private int calculateCreditScoreRisk(Integer creditScore) {
        if (creditScore < 600) return 40;
        if (creditScore < 650) return 30;
        if (creditScore < 680) return 22;
        if (creditScore < 700) return 18;
        if (creditScore < 750) return 10;
        if (creditScore < 800) return 5;
        return 0;
    }
    
    private int calculateDTIRisk(BigDecimal dti) {
        if (dti.compareTo(BigDecimal.valueOf(0.50)) > 0) return 25;
        if (dti.compareTo(BigDecimal.valueOf(0.43)) > 0) return 15;
        if (dti.compareTo(BigDecimal.valueOf(0.36)) > 0) return 8;
        if (dti.compareTo(BigDecimal.valueOf(0.28)) > 0) return 3;
        return 0;
    }
    
    private int calculateEmploymentRisk(Integer months) {
        if (months < 12) return 15;
        if (months < 24) return 8;
        if (months < 36) return 3;
        return 0;
    }
    
    private int calculateEmploymentTypeRisk(String type) {
        return switch (type) {
            case "SELF_EMPLOYED" -> 5;
            case "CONTRACT" -> 3;
            case "PART_TIME" -> 4;
            default -> 0;
        };
    }
    
    private int calculateLatePaymentRisk(Integer latePayments) {
        if (latePayments > 5) return 20;
        if (latePayments > 3) return 12;
        if (latePayments > 2) return 6;
        if (latePayments > 0) return 2;
        return 0;
    }
    
    /**
     * Get risk category based on score
     */
    public String getRiskCategory(Integer riskScore) {
        if (riskScore >= 70) return "HIGH_RISK";
        if (riskScore >= 40) return "MEDIUM_RISK";
        if (riskScore >= 20) return "LOW_RISK";
        return "MINIMAL_RISK";
    }
}

// Made with Bob
