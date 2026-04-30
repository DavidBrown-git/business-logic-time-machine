package com.modern.credit.service;

import com.modern.credit.model.LoanApplication;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Interest Rate Calculation Service
 * Separated concern for rate calculation
 * Uses externalized configuration
 */
@ApplicationScoped
public class InterestRateService {
    
    @ConfigProperty(name = "credit.interest-rate.base-rate")
    BigDecimal baseRate;
    
    @ConfigProperty(name = "credit.interest-rate.credit-score-tiers")
    List<CreditScoreTier> creditScoreTiers;
    
    @ConfigProperty(name = "credit.interest-rate.ltv-tiers")
    List<LtvTier> ltvTiers;
    
    /**
     * Calculate interest rate based on credit score and LTV
     */
    public BigDecimal calculateInterestRate(LoanApplication application) {
        BigDecimal rate = baseRate;
        
        // Apply credit score adjustment
        rate = rate.add(getCreditScoreAdjustment(application.creditScore()));
        
        // Apply LTV adjustment
        rate = rate.add(getLtvAdjustment(application.calculateLTV()));
        
        return rate.setScale(2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal getCreditScoreAdjustment(Integer creditScore) {
        // Find the applicable tier (tiers are ordered from highest to lowest)
        for (CreditScoreTier tier : creditScoreTiers) {
            if (creditScore >= tier.minScore()) {
                return tier.adjustment();
            }
        }
        return BigDecimal.ZERO;
    }
    
    private BigDecimal getLtvAdjustment(BigDecimal ltv) {
        // Find the applicable tier (tiers are ordered from lowest to highest)
        for (LtvTier tier : ltvTiers) {
            if (ltv.compareTo(tier.maxLtv()) <= 0) {
                return tier.adjustment();
            }
        }
        return BigDecimal.ZERO;
    }
    
    // Configuration records
    public record CreditScoreTier(Integer minScore, BigDecimal adjustment) {}
    public record LtvTier(BigDecimal maxLtv, BigDecimal adjustment) {}
}

// Made with Bob
