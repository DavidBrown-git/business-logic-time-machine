package com.modern.credit.service;

import com.modern.credit.model.LoanApplication;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test suite for Risk Scoring Service
 */
@QuarkusTest
@DisplayName("Risk Scoring Service Tests")
class RiskScoringServiceTest {
    
    @Inject
    RiskScoringService riskScoringService;
    
    @ParameterizedTest
    @DisplayName("Should calculate correct risk score for various credit scores")
    @CsvSource({
        "850, 0",   // Excellent
        "800, 0",   // Excellent
        "750, 5",   // Very Good
        "700, 10",  // Good
        "685, 18",  // Fair (new threshold)
        "680, 18",  // Fair (at threshold)
        "650, 22",  // Fair
        "600, 30",  // Poor
        "550, 40"   // Very Poor
    })
    void shouldCalculateRiskScoreForCreditScore(int creditScore, int expectedMinRisk) {
        LoanApplication application = createMinimalRiskApplication()
            .withCreditScore(creditScore)
            .build();
        
        Integer riskScore = riskScoringService.calculateRiskScore(application);
        
        assertThat(riskScore).isGreaterThanOrEqualTo(expectedMinRisk);
    }
    
    @Test
    @DisplayName("Should categorize minimal risk correctly")
    void shouldCategorizeMinimalRisk() {
        String category = riskScoringService.getRiskCategory(15);
        assertThat(category).isEqualTo("MINIMAL_RISK");
    }
    
    @Test
    @DisplayName("Should categorize low risk correctly")
    void shouldCategorizeLowRisk() {
        String category = riskScoringService.getRiskCategory(25);
        assertThat(category).isEqualTo("LOW_RISK");
    }
    
    @Test
    @DisplayName("Should categorize medium risk correctly")
    void shouldCategorizeMediumRisk() {
        String category = riskScoringService.getRiskCategory(50);
        assertThat(category).isEqualTo("MEDIUM_RISK");
    }
    
    @Test
    @DisplayName("Should categorize high risk correctly")
    void shouldCategorizeHighRisk() {
        String category = riskScoringService.getRiskCategory(75);
        assertThat(category).isEqualTo("HIGH_RISK");
    }
    
    @Test
    @DisplayName("Should cap risk score at 100")
    void shouldCapRiskScoreAt100() {
        LoanApplication application = new LoanApplication(
            "TEST001",
            550,  // Very low credit score
            BigDecimal.valueOf(25000),
            BigDecimal.valueOf(3000),  // High DTI
            6,  // Short employment
            "SELF_EMPLOYED",
            BigDecimal.valueOf(200000),
            BigDecimal.valueOf(250000),
            true,  // Has bankruptcy
            2,
            true,  // Has foreclosure
            10  // Many late payments
        );
        
        Integer riskScore = riskScoringService.calculateRiskScore(application);
        
        assertThat(riskScore).isLessThanOrEqualTo(100);
    }
    
    @Test
    @DisplayName("Should calculate higher risk for self-employed")
    void shouldCalculateHigherRiskForSelfEmployed() {
        LoanApplication fullTime = createMinimalRiskApplication()
            .withEmploymentType("FULL_TIME")
            .build();
        
        LoanApplication selfEmployed = createMinimalRiskApplication()
            .withEmploymentType("SELF_EMPLOYED")
            .build();
        
        Integer fullTimeRisk = riskScoringService.calculateRiskScore(fullTime);
        Integer selfEmployedRisk = riskScoringService.calculateRiskScore(selfEmployed);
        
        assertThat(selfEmployedRisk).isGreaterThan(fullTimeRisk);
    }
    
    @Test
    @DisplayName("Should calculate higher risk for high DTI")
    void shouldCalculateHigherRiskForHighDTI() {
        LoanApplication lowDTI = createMinimalRiskApplication()
            .withAnnualIncome(BigDecimal.valueOf(100000))
            .withMonthlyDebt(BigDecimal.valueOf(2000))  // 24% DTI
            .build();
        
        LoanApplication highDTI = createMinimalRiskApplication()
            .withAnnualIncome(BigDecimal.valueOf(100000))
            .withMonthlyDebt(BigDecimal.valueOf(4000))  // 48% DTI
            .build();
        
        Integer lowDTIRisk = riskScoringService.calculateRiskScore(lowDTI);
        Integer highDTIRisk = riskScoringService.calculateRiskScore(highDTI);
        
        assertThat(highDTIRisk).isGreaterThan(lowDTIRisk);
    }
    
    @Test
    @DisplayName("Should calculate higher risk for bankruptcy")
    void shouldCalculateHigherRiskForBankruptcy() {
        LoanApplication noBankruptcy = createMinimalRiskApplication()
            .withHasBankruptcy(false)
            .build();
        
        LoanApplication withBankruptcy = createMinimalRiskApplication()
            .withHasBankruptcy(true)
            .withBankruptcyYears(8)
            .build();
        
        Integer noBankruptcyRisk = riskScoringService.calculateRiskScore(noBankruptcy);
        Integer bankruptcyRisk = riskScoringService.calculateRiskScore(withBankruptcy);
        
        assertThat(bankruptcyRisk).isGreaterThan(noBankruptcyRisk);
    }
    
    // Helper method
    private ApplicationBuilder createMinimalRiskApplication() {
        return new ApplicationBuilder()
            .withCreditScore(800)
            .withAnnualIncome(BigDecimal.valueOf(100000))
            .withMonthlyDebt(BigDecimal.valueOf(2000))
            .withEmploymentMonths(60)
            .withEmploymentType("FULL_TIME")
            .withHasBankruptcy(false)
            .withHasForeclosure(false)
            .withLatePayments(0);
    }
    
    // Reuse builder from CreditApprovalServiceTest
    static class ApplicationBuilder {
        private String applicantId = "TEST001";
        private Integer creditScore = 720;
        private BigDecimal annualIncome = BigDecimal.valueOf(75000);
        private BigDecimal monthlyDebt = BigDecimal.valueOf(2000);
        private Integer employmentMonths = 36;
        private String employmentType = "FULL_TIME";
        private BigDecimal loanAmount = BigDecimal.valueOf(250000);
        private BigDecimal propertyValue = BigDecimal.valueOf(320000);
        private Boolean hasBankruptcy = false;
        private Integer bankruptcyYears = 0;
        private Boolean hasForeclosure = false;
        private Integer latePayments = 0;
        
        ApplicationBuilder withCreditScore(Integer creditScore) {
            this.creditScore = creditScore;
            return this;
        }
        
        ApplicationBuilder withAnnualIncome(BigDecimal annualIncome) {
            this.annualIncome = annualIncome;
            return this;
        }
        
        ApplicationBuilder withMonthlyDebt(BigDecimal monthlyDebt) {
            this.monthlyDebt = monthlyDebt;
            return this;
        }
        
        ApplicationBuilder withEmploymentMonths(Integer employmentMonths) {
            this.employmentMonths = employmentMonths;
            return this;
        }
        
        ApplicationBuilder withEmploymentType(String employmentType) {
            this.employmentType = employmentType;
            return this;
        }
        
        ApplicationBuilder withHasBankruptcy(Boolean hasBankruptcy) {
            this.hasBankruptcy = hasBankruptcy;
            return this;
        }
        
        ApplicationBuilder withBankruptcyYears(Integer bankruptcyYears) {
            this.bankruptcyYears = bankruptcyYears;
            return this;
        }
        
        ApplicationBuilder withHasForeclosure(Boolean hasForeclosure) {
            this.hasForeclosure = hasForeclosure;
            return this;
        }
        
        ApplicationBuilder withLatePayments(Integer latePayments) {
            this.latePayments = latePayments;
            return this;
        }
        
        LoanApplication build() {
            return new LoanApplication(
                applicantId, creditScore, annualIncome, monthlyDebt,
                employmentMonths, employmentType, loanAmount, propertyValue,
                hasBankruptcy, bankruptcyYears, hasForeclosure, latePayments
            );
        }
    }
}

// Made with Bob
