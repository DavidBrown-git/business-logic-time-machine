package com.modern.credit.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Loan Application Request DTO
 * Clean, immutable data transfer object with validation
 */
public record LoanApplication(
    
    @NotBlank(message = "Applicant ID is required")
    String applicantId,
    
    @NotNull(message = "Credit score is required")
    @Min(value = 300, message = "Credit score must be at least 300")
    @Max(value = 850, message = "Credit score cannot exceed 850")
    Integer creditScore,
    
    @NotNull(message = "Annual income is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Annual income must be positive")
    BigDecimal annualIncome,
    
    @NotNull(message = "Monthly debt is required")
    @DecimalMin(value = "0.0", message = "Monthly debt cannot be negative")
    BigDecimal monthlyDebt,
    
    @NotNull(message = "Employment months is required")
    @Min(value = 0, message = "Employment months cannot be negative")
    Integer employmentMonths,
    
    @NotBlank(message = "Employment type is required")
    @Pattern(regexp = "FULL_TIME|PART_TIME|SELF_EMPLOYED|CONTRACT|RETIRED", 
             message = "Invalid employment type")
    String employmentType,
    
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Loan amount must be positive")
    BigDecimal loanAmount,
    
    @NotNull(message = "Property value is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Property value must be positive")
    BigDecimal propertyValue,
    
    @NotNull(message = "Bankruptcy status is required")
    Boolean hasBankruptcy,
    
    @Min(value = 0, message = "Bankruptcy years cannot be negative")
    Integer bankruptcyYears,
    
    @NotNull(message = "Foreclosure status is required")
    Boolean hasForeclosure,
    
    @NotNull(message = "Late payments count is required")
    @Min(value = 0, message = "Late payments cannot be negative")
    Integer latePayments
) {
    
    /**
     * Calculate debt-to-income ratio
     */
    public BigDecimal calculateDTI() {
        BigDecimal monthlyIncome = annualIncome.divide(BigDecimal.valueOf(12), 4, BigDecimal.ROUND_HALF_UP);
        return monthlyDebt.divide(monthlyIncome, 4, BigDecimal.ROUND_HALF_UP);
    }
    
    /**
     * Calculate loan-to-value ratio
     */
    public BigDecimal calculateLTV() {
        return loanAmount.divide(propertyValue, 4, BigDecimal.ROUND_HALF_UP);
    }
    
    /**
     * Check if self-employed
     */
    public boolean isSelfEmployed() {
        return "SELF_EMPLOYED".equals(employmentType);
    }
    
    /**
     * Check if high-value loan
     */
    public boolean isHighValueLoan(BigDecimal threshold) {
        return loanAmount.compareTo(threshold) > 0;
    }
}

// Made with Bob
