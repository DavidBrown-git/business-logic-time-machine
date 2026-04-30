-- Legacy Credit Approval System Database Schema
-- WARNING: This is a simplified schema for demonstration purposes

CREATE DATABASE IF NOT EXISTS creditdb;
USE creditdb;

-- Applicants table
CREATE TABLE IF NOT EXISTS applicants (
    id VARCHAR(50) PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(20),
    credit_score INT NOT NULL,
    annual_income DECIMAL(12, 2) NOT NULL,
    monthly_debt DECIMAL(10, 2) NOT NULL,
    employment_months INT NOT NULL,
    employment_type VARCHAR(50) NOT NULL,
    employer_name VARCHAR(255),
    has_bankruptcy BOOLEAN DEFAULT FALSE,
    bankruptcy_years INT DEFAULT 0,
    has_foreclosure BOOLEAN DEFAULT FALSE,
    late_payments_12m INT DEFAULT 0,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Approvals table
CREATE TABLE IF NOT EXISTS approvals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    applicant_id VARCHAR(50) NOT NULL,
    loan_amount DECIMAL(12, 2) NOT NULL,
    property_value DECIMAL(12, 2),
    interest_rate DECIMAL(5, 2),
    decision VARCHAR(20) NOT NULL,
    risk_score INT,
    risk_category VARCHAR(50),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (applicant_id) REFERENCES applicants(id)
);

-- Approval log table (audit trail)
CREATE TABLE IF NOT EXISTS approval_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    applicant_id VARCHAR(50) NOT NULL,
    decision VARCHAR(20) NOT NULL,
    reason TEXT,
    amount DECIMAL(12, 2),
    interest_rate DECIMAL(5, 2),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (applicant_id) REFERENCES applicants(id)
);

-- Sample data for testing
INSERT INTO applicants (id, first_name, last_name, email, phone, credit_score, annual_income, monthly_debt, employment_months, employment_type, employer_name, has_bankruptcy, bankruptcy_years, has_foreclosure, late_payments_12m)
VALUES 
    ('APP001', 'John', 'Smith', 'john.smith@email.com', '555-0101', 750, 85000.00, 2500.00, 48, 'FULL_TIME', 'Tech Corp', FALSE, 0, FALSE, 0),
    ('APP002', 'Jane', 'Doe', 'jane.doe@email.com', '555-0102', 680, 65000.00, 2800.00, 36, 'FULL_TIME', 'Finance Inc', FALSE, 0, FALSE, 1),
    ('APP003', 'Bob', 'Johnson', 'bob.j@email.com', '555-0103', 720, 95000.00, 3200.00, 60, 'SELF_EMPLOYED', 'Self', FALSE, 0, FALSE, 0),
    ('APP004', 'Alice', 'Williams', 'alice.w@email.com', '555-0104', 650, 55000.00, 2200.00, 24, 'FULL_TIME', 'Retail Co', FALSE, 0, FALSE, 2),
    ('APP005', 'Charlie', 'Brown', 'charlie.b@email.com', '555-0105', 800, 120000.00, 3500.00, 72, 'FULL_TIME', 'Big Bank', FALSE, 0, FALSE, 0),
    ('APP006', 'Diana', 'Martinez', 'diana.m@email.com', '555-0106', 620, 48000.00, 2000.00, 18, 'PART_TIME', 'Service Co', TRUE, 8, FALSE, 3),
    ('APP007', 'Edward', 'Davis', 'edward.d@email.com', '555-0107', 780, 105000.00, 4000.00, 84, 'FULL_TIME', 'Engineering Ltd', FALSE, 0, FALSE, 0),
    ('APP008', 'Fiona', 'Garcia', 'fiona.g@email.com', '555-0108', 690, 72000.00, 2900.00, 30, 'CONTRACT', 'Consulting Group', FALSE, 0, FALSE, 1);

-- Create indexes for performance
CREATE INDEX idx_credit_score ON applicants(credit_score);
CREATE INDEX idx_applicant_decision ON approvals(applicant_id, decision);
CREATE INDEX idx_approval_date ON approvals(created_date);
CREATE INDEX idx_log_timestamp ON approval_log(timestamp);

-- Made with Bob
