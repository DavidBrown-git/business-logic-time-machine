package com.legacy.credit;

/**
 * Legacy Risk Calculator
 * Anti-patterns:
 * - Complex nested conditionals
 * - Magic numbers everywhere
 * - No clear business rule documentation
 * - Difficult to test
 */
public class RiskCalculator {
    
    /**
     * Calculate risk score based on multiple factors
     * Returns a risk score from 0-100 (higher = more risky)
     */
    public static int calculateRiskScore(
            int creditScore,
            double debtToIncomeRatio,
            int employmentMonths,
            boolean hasBankruptcy,
            boolean hasForeclosure,
            int latePayments,
            String employmentType) {
        
        int riskScore = 0;
        
        // Credit score impact (inverted - lower score = higher risk)
        if (creditScore < 600) {
            riskScore += 40;
        } else if (creditScore < 650) {
            riskScore += 30;
        } else if (creditScore < 680) {
            // NEW: Adjusted for new minimum threshold
            riskScore += 22;
        } else if (creditScore < 700) {
            riskScore += 18;
        } else if (creditScore < 750) {
            riskScore += 10;
        } else if (creditScore < 800) {
            riskScore += 5;
        }
        // 800+ adds 0 risk
        
        // Debt-to-income ratio impact
        if (debtToIncomeRatio > 0.50) {
            riskScore += 25;
        } else if (debtToIncomeRatio > 0.43) {
            riskScore += 15;
        } else if (debtToIncomeRatio > 0.36) {
            riskScore += 8;
        } else if (debtToIncomeRatio > 0.28) {
            riskScore += 3;
        }
        
        // Employment stability impact
        if (employmentMonths < 12) {
            riskScore += 15;
        } else if (employmentMonths < 24) {
            riskScore += 8;
        } else if (employmentMonths < 36) {
            riskScore += 3;
        }
        
        // Employment type impact
        if (employmentType.equals("SELF_EMPLOYED")) {
            riskScore += 5;
        } else if (employmentType.equals("CONTRACT")) {
            riskScore += 3;
        } else if (employmentType.equals("PART_TIME")) {
            riskScore += 4;
        }
        
        // Bankruptcy impact
        if (hasBankruptcy) {
            riskScore += 20;
        }
        
        // Foreclosure impact
        if (hasForeclosure) {
            riskScore += 25;
        }
        
        // Late payments impact
        if (latePayments > 5) {
            riskScore += 20;
        } else if (latePayments > 3) {
            riskScore += 12;
        } else if (latePayments > 2) {
            riskScore += 6;
        } else if (latePayments > 0) {
            riskScore += 2;
        }
        
        return Math.min(riskScore, 100); // Cap at 100
    }
    
    /**
     * Determine risk category
     */
    public static String getRiskCategory(int riskScore) {
        if (riskScore >= 70) {
            return "HIGH_RISK";
        } else if (riskScore >= 40) {
            return "MEDIUM_RISK";
        } else if (riskScore >= 20) {
            return "LOW_RISK";
        } else {
            return "MINIMAL_RISK";
        }
    }
    
    /**
     * Calculate interest rate adjustment based on risk
     */
    public static double getRiskAdjustment(int riskScore) {
        if (riskScore >= 70) {
            return 2.0; // +2% for high risk
        } else if (riskScore >= 40) {
            return 1.0; // +1% for medium risk
        } else if (riskScore >= 20) {
            return 0.5; // +0.5% for low risk
        } else {
            return 0.0; // No adjustment for minimal risk
        }
    }
}

// Made with Bob
