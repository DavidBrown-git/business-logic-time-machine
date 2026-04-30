package com.legacy.credit;

import java.util.ArrayList;
import java.util.List;

/**
 * Legacy Applicant Validator
 * Anti-patterns:
 * - Returns strings instead of structured errors
 * - Mixed validation and business logic
 * - No clear separation of validation rules
 */
public class ApplicantValidator {
    
    /**
     * Validate applicant data
     * Returns list of validation errors (empty if valid)
     */
    public static List<String> validateApplicant(
            String applicantId,
            int creditScore,
            double annualIncome,
            double monthlyDebt,
            int employmentMonths,
            String employmentType,
            double loanAmount,
            double propertyValue) {
        
        List<String> errors = new ArrayList<>();
        
        // Basic field validation
        if (applicantId == null || applicantId.trim().isEmpty()) {
            errors.add("Applicant ID is required");
        }
        
        if (creditScore < 300 || creditScore > 850) {
            errors.add("Credit score must be between 300 and 850");
        }
        
        if (annualIncome < 0) {
            errors.add("Annual income cannot be negative");
        }
        
        if (monthlyDebt < 0) {
            errors.add("Monthly debt cannot be negative");
        }
        
        if (employmentMonths < 0) {
            errors.add("Employment months cannot be negative");
        }
        
        if (employmentType == null || employmentType.trim().isEmpty()) {
            errors.add("Employment type is required");
        } else {
            // Validate employment type enum
            if (!isValidEmploymentType(employmentType)) {
                errors.add("Invalid employment type. Must be: FULL_TIME, PART_TIME, SELF_EMPLOYED, CONTRACT, or RETIRED");
            }
        }
        
        if (loanAmount <= 0) {
            errors.add("Loan amount must be greater than zero");
        }
        
        if (propertyValue <= 0) {
            errors.add("Property value must be greater than zero");
        }
        
        if (loanAmount > propertyValue) {
            errors.add("Loan amount cannot exceed property value");
        }
        
        // Business rule validations (mixed with data validation - BAD PRACTICE)
        if (loanAmount > 2000000) {
            errors.add("Loan amount exceeds maximum allowed ($2,000,000)");
        }
        
        if (annualIncome > 0 && monthlyDebt > 0) {
            double monthlyIncome = annualIncome / 12.0;
            double dti = monthlyDebt / monthlyIncome;
            if (dti > 0.50) {
                errors.add("Debt-to-income ratio exceeds maximum allowed (50%)");
            }
        }
        
        return errors;
    }
    
    /**
     * Check if employment type is valid
     */
    private static boolean isValidEmploymentType(String type) {
        return type.equals("FULL_TIME") ||
               type.equals("PART_TIME") ||
               type.equals("SELF_EMPLOYED") ||
               type.equals("CONTRACT") ||
               type.equals("RETIRED");
    }
    
    /**
     * Validate that all required documents are present
     */
    public static List<String> validateDocuments(
            boolean hasProofOfIncome,
            boolean hasProofOfEmployment,
            boolean hasCreditReport,
            boolean hasPropertyAppraisal) {
        
        List<String> errors = new ArrayList<>();
        
        if (!hasProofOfIncome) {
            errors.add("Proof of income is required");
        }
        
        if (!hasProofOfEmployment) {
            errors.add("Proof of employment is required");
        }
        
        if (!hasCreditReport) {
            errors.add("Credit report is required");
        }
        
        if (!hasPropertyAppraisal) {
            errors.add("Property appraisal is required");
        }
        
        return errors;
    }
}

// Made with Bob
