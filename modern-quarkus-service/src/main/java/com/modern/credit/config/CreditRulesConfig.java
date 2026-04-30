package com.modern.credit.config;

import io.smallrye.config.ConfigMapping;
import java.math.BigDecimal;
import java.util.List;

/**
 * Externalized Business Rules Configuration
 * Type-safe configuration mapping from application.yml
 * Changes to rules only require configuration update, no code changes!
 */
@ConfigMapping(prefix = "credit.rules")
public interface CreditRulesConfig {
    
    /**
     * Core approval rules
     */
    Integer minCreditScore();
    BigDecimal minAnnualIncome();
    BigDecimal maxDebtToIncomeRatio();
    Integer minEmploymentMonths();
    BigDecimal maxLoanToValueRatio();
    
    /**
     * Credit history rules
     */
    Integer bankruptcyWaitingYears();
    Integer maxLatePayments();
    Boolean allowForeclosure();
    
    /**
     * Self-employed specific rules
     */
    SelfEmployedRules selfEmployed();
    
    interface SelfEmployedRules {
        Integer minCreditScore();
        Integer minEmploymentMonths();
    }
    
    /**
     * High-value loan rules
     */
    HighValueRules highValue();
    
    interface HighValueRules {
        BigDecimal threshold();
        Integer minCreditScore();
        BigDecimal maxDebtToIncomeRatio();
    }
}

/**
 * Interest Rate Configuration
 */
@ConfigMapping(prefix = "credit.interest-rate")
interface InterestRateConfig {
    
    BigDecimal baseRate();
    
    List<CreditScoreTier> creditScoreTiers();
    
    interface CreditScoreTier {
        Integer minScore();
        BigDecimal adjustment();
    }
    
    List<LtvTier> ltvTiers();
    
    interface LtvTier {
        BigDecimal maxLtv();
        BigDecimal adjustment();
    }
}

/**
 * Feature Flags Configuration
 */
@ConfigMapping(prefix = "features")
interface FeatureFlagsConfig {
    
    Boolean newCreditScoreThreshold();
    Boolean enhancedRiskScoring();
    Boolean realTimeCreditCheck();
}

// Made with Bob
