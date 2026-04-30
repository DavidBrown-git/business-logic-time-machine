package com.legacy.credit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;
import java.util.Properties;

/**
 * Legacy Credit Approval Service
 * WARNING: This is legacy code with multiple anti-patterns
 * - Tight coupling to database
 * - Mixed business logic and data access
 * - Hard-coded business rules
 * - No separation of concerns
 * - Poor error handling
 * - No logging
 * - Magic numbers everywhere
 */
public class CreditApprovalService {
    
    private Connection dbConnection;
    private Properties config;
    
    // Hard-coded database configuration (BAD PRACTICE)
    private static final String DB_URL = "jdbc:mysql://localhost:3306/creditdb";
    private static final String DB_USER = "admin";
    private static final String DB_PASS = "password123";
    
    // Hard-coded business rules (BAD PRACTICE)
    // MODIFIED: Changed from 700 to 680 to expand market reach
    private static final int MIN_CREDIT_SCORE = 680;
    private static final double MIN_INCOME = 30000.0;
    private static final double MAX_DEBT_TO_INCOME_RATIO = 0.43;
    private static final int MIN_EMPLOYMENT_MONTHS = 24;
    private static final double MAX_LOAN_TO_VALUE_RATIO = 0.80;
    
    public CreditApprovalService() {
        try {
            // Direct database connection in constructor (BAD PRACTICE)
            Class.forName("com.mysql.jdbc.Driver");
            this.dbConnection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (Exception e) {
            e.printStackTrace(); // Poor error handling
        }
    }
    
    /**
     * Main approval method with all business logic mixed together
     */
    public String approveLoan(String applicantId, double loanAmount, double propertyValue) {
        try {
            // Fetch applicant data directly from database (tight coupling)
            String query = "SELECT * FROM applicants WHERE id = ?";
            PreparedStatement stmt = dbConnection.prepareStatement(query);
            stmt.setString(1, applicantId);
            ResultSet rs = stmt.executeQuery();
            
            if (!rs.next()) {
                return "REJECTED: Applicant not found";
            }
            
            // Extract data
            int creditScore = rs.getInt("credit_score");
            double annualIncome = rs.getDouble("annual_income");
            double monthlyDebt = rs.getDouble("monthly_debt");
            int employmentMonths = rs.getInt("employment_months");
            String employmentType = rs.getString("employment_type");
            boolean hasBankruptcy = rs.getBoolean("has_bankruptcy");
            int bankruptcyYears = rs.getInt("bankruptcy_years");
            boolean hasForeclosure = rs.getBoolean("has_foreclosure");
            int latePayments = rs.getInt("late_payments_12m");
            
            // Complex nested business logic (hard to maintain)
            
            // Rule 1: Credit Score Check
            if (creditScore < MIN_CREDIT_SCORE) {
                logRejection(applicantId, "Credit score too low: " + creditScore);
                return "REJECTED: Credit score below minimum threshold of " + MIN_CREDIT_SCORE;
            }
            
            // Rule 2: Income Check
            if (annualIncome < MIN_INCOME) {
                logRejection(applicantId, "Income too low: " + annualIncome);
                return "REJECTED: Annual income below minimum of $" + MIN_INCOME;
            }
            
            // Rule 3: Debt-to-Income Ratio
            double monthlyIncome = annualIncome / 12.0;
            double debtToIncomeRatio = monthlyDebt / monthlyIncome;
            
            if (debtToIncomeRatio > MAX_DEBT_TO_INCOME_RATIO) {
                logRejection(applicantId, "DTI too high: " + debtToIncomeRatio);
                return "REJECTED: Debt-to-income ratio " + 
                       String.format("%.2f", debtToIncomeRatio * 100) + 
                       "% exceeds maximum of " + (MAX_DEBT_TO_INCOME_RATIO * 100) + "%";
            }
            
            // Rule 4: Employment Stability
            if (employmentMonths < MIN_EMPLOYMENT_MONTHS) {
                logRejection(applicantId, "Employment too short: " + employmentMonths);
                return "REJECTED: Employment history less than " + MIN_EMPLOYMENT_MONTHS + " months";
            }
            
            // Rule 5: Employment Type Check
            if (employmentType.equals("SELF_EMPLOYED")) {
                // Self-employed need higher credit score
                if (creditScore < 720) {
                    logRejection(applicantId, "Self-employed with insufficient credit score");
                    return "REJECTED: Self-employed applicants require credit score of 720+";
                }
                // Self-employed need 36 months employment
                if (employmentMonths < 36) {
                    logRejection(applicantId, "Self-employed with insufficient employment history");
                    return "REJECTED: Self-employed applicants require 36+ months employment";
                }
            }
            
            // Rule 6: Loan-to-Value Ratio
            double loanToValueRatio = loanAmount / propertyValue;
            if (loanToValueRatio > MAX_LOAN_TO_VALUE_RATIO) {
                logRejection(applicantId, "LTV too high: " + loanToValueRatio);
                return "REJECTED: Loan-to-value ratio " + 
                       String.format("%.2f", loanToValueRatio * 100) + 
                       "% exceeds maximum of " + (MAX_LOAN_TO_VALUE_RATIO * 100) + "%";
            }
            
            // Rule 7: Bankruptcy Check
            if (hasBankruptcy) {
                if (bankruptcyYears < 7) {
                    logRejection(applicantId, "Recent bankruptcy: " + bankruptcyYears + " years ago");
                    return "REJECTED: Bankruptcy within last 7 years";
                }
            }
            
            // Rule 8: Foreclosure Check
            if (hasForeclosure) {
                logRejection(applicantId, "Previous foreclosure on record");
                return "REJECTED: Previous foreclosure on record";
            }
            
            // Rule 9: Late Payments Check
            if (latePayments > 2) {
                logRejection(applicantId, "Too many late payments: " + latePayments);
                return "REJECTED: More than 2 late payments in last 12 months";
            }
            
            // Rule 10: High-value loan additional checks
            if (loanAmount > 500000) {
                if (creditScore < 740) {
                    logRejection(applicantId, "High-value loan requires higher credit score");
                    return "REJECTED: Loans over $500,000 require credit score of 740+";
                }
                if (debtToIncomeRatio > 0.36) {
                    logRejection(applicantId, "High-value loan requires lower DTI");
                    return "REJECTED: Loans over $500,000 require DTI below 36%";
                }
            }
            
            // Calculate interest rate based on credit score (more hard-coded logic)
            double interestRate = calculateInterestRate(creditScore, loanToValueRatio);
            
            // If we made it here, approve the loan
            logApproval(applicantId, loanAmount, interestRate);
            
            // Store approval in database (mixed concerns)
            storeApproval(applicantId, loanAmount, interestRate, "APPROVED");
            
            return "APPROVED: Loan amount $" + loanAmount + 
                   " at " + String.format("%.2f", interestRate) + "% interest rate";
            
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR: System error during approval process";
        }
    }
    
    /**
     * Calculate interest rate based on risk factors
     * More hard-coded business logic
     */
    private double calculateInterestRate(int creditScore, double loanToValueRatio) {
        double baseRate = 3.5; // Base rate (hard-coded)
        
        // Credit score adjustments
        if (creditScore >= 800) {
            baseRate -= 0.5;
        } else if (creditScore >= 760) {
            baseRate -= 0.25;
        } else if (creditScore >= 720) {
            baseRate += 0.0;
        } else if (creditScore >= 700) {
            baseRate += 0.25;
        } else if (creditScore >= 680) {
            // NEW: Higher rate for new 680-699 segment to offset risk
            baseRate += 0.50;
        }
        
        // LTV adjustments
        if (loanToValueRatio > 0.80) {
            baseRate += 0.5;
        } else if (loanToValueRatio > 0.70) {
            baseRate += 0.25;
        }
        
        return baseRate;
    }
    
    /**
     * Log rejection to database (should be separate concern)
     */
    private void logRejection(String applicantId, String reason) {
        try {
            String sql = "INSERT INTO approval_log (applicant_id, decision, reason, timestamp) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, applicantId);
            stmt.setString(2, "REJECTED");
            stmt.setString(3, reason);
            stmt.setTimestamp(4, new java.sql.Timestamp(new Date().getTime()));
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Log approval to database (should be separate concern)
     */
    private void logApproval(String applicantId, double amount, double rate) {
        try {
            String sql = "INSERT INTO approval_log (applicant_id, decision, amount, interest_rate, timestamp) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, applicantId);
            stmt.setString(2, "APPROVED");
            stmt.setDouble(3, amount);
            stmt.setDouble(4, rate);
            stmt.setTimestamp(5, new java.sql.Timestamp(new Date().getTime()));
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Store approval decision (should be separate concern)
     */
    private void storeApproval(String applicantId, double amount, double rate, String decision) {
        try {
            String sql = "INSERT INTO approvals (applicant_id, loan_amount, interest_rate, decision, created_date) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, applicantId);
            stmt.setDouble(2, amount);
            stmt.setDouble(3, rate);
            stmt.setString(4, decision);
            stmt.setTimestamp(5, new java.sql.Timestamp(new Date().getTime()));
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * No proper resource cleanup (BAD PRACTICE)
     */
    public void close() {
        try {
            if (dbConnection != null) {
                dbConnection.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// Made with Bob
