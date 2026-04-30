package com.modern.credit.service;

import com.modern.credit.config.CreditRulesConfig;
import com.modern.credit.model.ApprovalDecision;
import com.modern.credit.model.LoanApplication;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test suite for Credit Approval Service
 * Demonstrates modern testing practices with JUnit 5
 */
@QuarkusTest
@DisplayName("Credit Approval Service Tests")
class CreditApprovalServiceTest {
    
    @Inject
    CreditApprovalService approvalService;
    
    @Inject
    CreditRulesConfig rulesConfig;
    
    @Nested
    @DisplayName("Credit Score Threshold Tests (680)")
    class CreditScoreTests {
        
        @Test
        @DisplayName("Should approve application with credit score exactly at threshold (680)")
        void shouldApproveAtThreshold() {
            LoanApplication application = createValidApplication()
                .withCreditScore(680);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
            assertThat(decision.interestRate()).isNotNull();
        }
        
        @Test
        @DisplayName("Should reject application with credit score below threshold (679)")
        void shouldRejectBelowThreshold() {
            LoanApplication application = createValidApplication()
                .withCreditScore(679);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("Credit score"));
        }
        
        @Test
        @DisplayName("Should approve application with credit score above threshold (700)")
        void shouldApproveAboveThreshold() {
            LoanApplication application = createValidApplication()
                .withCreditScore(700);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
        }
        
        @Test
        @DisplayName("Should approve application with excellent credit score (800+)")
        void shouldApproveExcellentCredit() {
            LoanApplication application = createValidApplication()
                .withCreditScore(820);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
            assertThat(decision.interestRate()).isLessThan(BigDecimal.valueOf(3.5));
        }
    }
    
    @Nested
    @DisplayName("Income Verification Tests")
    class IncomeTests {
        
        @Test
        @DisplayName("Should approve with minimum income ($30,000)")
        void shouldApproveMinimumIncome() {
            LoanApplication application = createValidApplication()
                .withAnnualIncome(BigDecimal.valueOf(30000));
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
        }
        
        @Test
        @DisplayName("Should reject with income below minimum")
        void shouldRejectLowIncome() {
            LoanApplication application = createValidApplication()
                .withAnnualIncome(BigDecimal.valueOf(29999));
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("income"));
        }
    }
    
    @Nested
    @DisplayName("Debt-to-Income Ratio Tests")
    class DTITests {
        
        @Test
        @DisplayName("Should approve with DTI at maximum (43%)")
        void shouldApproveMaxDTI() {
            LoanApplication application = createValidApplication()
                .withAnnualIncome(BigDecimal.valueOf(60000))
                .withMonthlyDebt(BigDecimal.valueOf(2150)); // 43% DTI
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
        }
        
        @Test
        @DisplayName("Should reject with DTI above maximum")
        void shouldRejectHighDTI() {
            LoanApplication application = createValidApplication()
                .withAnnualIncome(BigDecimal.valueOf(60000))
                .withMonthlyDebt(BigDecimal.valueOf(2200)); // 44% DTI
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("Debt-to-income"));
        }
        
        @Test
        @DisplayName("Should approve with low DTI (20%)")
        void shouldApproveLowDTI() {
            LoanApplication application = createValidApplication()
                .withAnnualIncome(BigDecimal.valueOf(100000))
                .withMonthlyDebt(BigDecimal.valueOf(1666)); // 20% DTI
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
        }
    }
    
    @Nested
    @DisplayName("Self-Employed Applicant Tests")
    class SelfEmployedTests {
        
        @Test
        @DisplayName("Should reject self-employed with credit score below 720")
        void shouldRejectSelfEmployedLowCredit() {
            LoanApplication application = createValidApplication()
                .withEmploymentType("SELF_EMPLOYED")
                .withCreditScore(715);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("Self-employed"));
        }
        
        @Test
        @DisplayName("Should reject self-employed with insufficient business duration")
        void shouldRejectSelfEmployedShortDuration() {
            LoanApplication application = createValidApplication()
                .withEmploymentType("SELF_EMPLOYED")
                .withCreditScore(750)
                .withEmploymentMonths(30);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("36 months"));
        }
        
        @Test
        @DisplayName("Should approve self-employed meeting all requirements")
        void shouldApproveSelfEmployed() {
            LoanApplication application = createValidApplication()
                .withEmploymentType("SELF_EMPLOYED")
                .withCreditScore(750)
                .withEmploymentMonths(48);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
        }
    }
    
    @Nested
    @DisplayName("High-Value Loan Tests (>$500k)")
    class HighValueLoanTests {
        
        @Test
        @DisplayName("Should reject high-value loan with credit score below 740")
        void shouldRejectHighValueLowCredit() {
            LoanApplication application = createValidApplication()
                .withLoanAmount(BigDecimal.valueOf(600000))
                .withPropertyValue(BigDecimal.valueOf(800000))
                .withCreditScore(735);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("High-value"));
        }
        
        @Test
        @DisplayName("Should reject high-value loan with DTI above 36%")
        void shouldRejectHighValueHighDTI() {
            LoanApplication application = createValidApplication()
                .withLoanAmount(BigDecimal.valueOf(600000))
                .withPropertyValue(BigDecimal.valueOf(800000))
                .withCreditScore(750)
                .withAnnualIncome(BigDecimal.valueOf(150000))
                .withMonthlyDebt(BigDecimal.valueOf(4700)); // 37.6% DTI
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("DTI"));
        }
        
        @Test
        @DisplayName("Should approve high-value loan meeting all requirements")
        void shouldApproveHighValueLoan() {
            LoanApplication application = createValidApplication()
                .withLoanAmount(BigDecimal.valueOf(600000))
                .withPropertyValue(BigDecimal.valueOf(800000))
                .withCreditScore(760)
                .withAnnualIncome(BigDecimal.valueOf(200000))
                .withMonthlyDebt(BigDecimal.valueOf(5000)); // 30% DTI
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
        }
    }
    
    @Nested
    @DisplayName("Credit History Tests")
    class CreditHistoryTests {
        
        @Test
        @DisplayName("Should reject with recent bankruptcy (< 7 years)")
        void shouldRejectRecentBankruptcy() {
            LoanApplication application = createValidApplication()
                .withHasBankruptcy(true)
                .withBankruptcyYears(5);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("Bankruptcy"));
        }
        
        @Test
        @DisplayName("Should approve with old bankruptcy (>= 7 years)")
        void shouldApproveOldBankruptcy() {
            LoanApplication application = createValidApplication()
                .withHasBankruptcy(true)
                .withBankruptcyYears(8);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
        }
        
        @Test
        @DisplayName("Should reject with foreclosure")
        void shouldRejectForeclosure() {
            LoanApplication application = createValidApplication()
                .withHasForeclosure(true);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("foreclosure"));
        }
        
        @Test
        @DisplayName("Should reject with too many late payments")
        void shouldRejectManyLatePayments() {
            LoanApplication application = createValidApplication()
                .withLatePayments(3);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("Late payments"));
        }
        
        @Test
        @DisplayName("Should approve with acceptable late payments (2)")
        void shouldApproveAcceptableLatePayments() {
            LoanApplication application = createValidApplication()
                .withLatePayments(2);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
        }
    }
    
    @Nested
    @DisplayName("Interest Rate Calculation Tests")
    class InterestRateTests {
        
        @Test
        @DisplayName("Should calculate lower rate for excellent credit (800+)")
        void shouldCalculateLowerRateExcellentCredit() {
            LoanApplication application = createValidApplication()
                .withCreditScore(820);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
            assertThat(decision.interestRate()).isLessThan(BigDecimal.valueOf(3.5));
        }
        
        @Test
        @DisplayName("Should calculate higher rate for new threshold segment (680-699)")
        void shouldCalculateHigherRateNewSegment() {
            LoanApplication application = createValidApplication()
                .withCreditScore(685);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.APPROVED);
            assertThat(decision.interestRate()).isGreaterThan(BigDecimal.valueOf(3.5));
        }
    }
    
    @Nested
    @DisplayName("Multiple Rejection Reasons Tests")
    class MultipleRejectionTests {
        
        @Test
        @DisplayName("Should list all rejection reasons when multiple rules fail")
        void shouldListAllRejectionReasons() {
            LoanApplication application = createValidApplication()
                .withCreditScore(650)
                .withAnnualIncome(BigDecimal.valueOf(25000))
                .withLatePayments(5);
            
            ApprovalDecision decision = approvalService.evaluateApplication(application);
            
            assertThat(decision.status()).isEqualTo(ApprovalDecision.DecisionStatus.REJECTED);
            assertThat(decision.reasons()).hasSizeGreaterThan(1);
            assertThat(decision.reasons()).anyMatch(r -> r.contains("Credit score"));
            assertThat(decision.reasons()).anyMatch(r -> r.contains("income"));
            assertThat(decision.reasons()).anyMatch(r -> r.contains("Late payments"));
        }
    }
    
    // Helper method to create valid application
    private ApplicationBuilder createValidApplication() {
        return new ApplicationBuilder();
    }
    
    // Builder for test data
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
        
        ApplicationBuilder withLoanAmount(BigDecimal loanAmount) {
            this.loanAmount = loanAmount;
            return this;
        }
        
        ApplicationBuilder withPropertyValue(BigDecimal propertyValue) {
            this.propertyValue = propertyValue;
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
