# Legacy Credit Approval System

## ⚠️ WARNING: This is Legacy Code
This system represents a typical legacy enterprise application with multiple anti-patterns and technical debt. It is used for demonstration purposes to showcase modernization techniques.

## Overview
A monolithic credit approval system built with legacy Java patterns. The system evaluates loan applications based on multiple business rules including credit score, income, debt-to-income ratio, employment history, and other risk factors.

## Architecture Problems (Anti-Patterns)

### 1. **Tight Coupling**
- Direct database connections in business logic
- No dependency injection
- Hard-coded dependencies

### 2. **Mixed Concerns**
- Business logic mixed with data access
- Validation mixed with business rules
- No clear separation of layers

### 3. **Hard-Coded Configuration**
- Database credentials in code
- Business rules as constants
- No externalized configuration

### 4. **Poor Error Handling**
- Generic exception catching
- printStackTrace() instead of proper logging
- No structured error responses

### 5. **No Testing**
- Tightly coupled code makes testing difficult
- No unit tests
- No integration tests

### 6. **Magic Numbers**
- Business rules embedded as literals
- No clear documentation of thresholds
- Difficult to change rules

### 7. **Singleton Anti-Pattern**
- DatabaseHelper uses singleton with static state
- Not thread-safe
- Difficult to test

### 8. **No Observability**
- No metrics
- No structured logging
- No monitoring capabilities

## Business Rules

### Core Approval Rules
1. **Credit Score**: Minimum 700 (hard-coded)
2. **Annual Income**: Minimum $30,000
3. **Debt-to-Income Ratio**: Maximum 43%
4. **Employment History**: Minimum 24 months
5. **Loan-to-Value Ratio**: Maximum 80%
6. **Bankruptcy**: Must be 7+ years ago
7. **Foreclosure**: Automatic rejection
8. **Late Payments**: Maximum 2 in last 12 months

### Special Rules
- **Self-Employed**: Requires 720+ credit score and 36+ months employment
- **High-Value Loans** (>$500k): Requires 740+ credit score and <36% DTI
- **Interest Rate**: Calculated based on credit score and LTV ratio

## Project Structure
```
legacy-credit-system/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── legacy/
│       │           └── credit/
│       │               ├── CreditApprovalService.java    # Main business logic
│       │               ├── DatabaseHelper.java           # Database access
│       │               ├── RiskCalculator.java          # Risk scoring
│       │               └── ApplicantValidator.java      # Input validation
│       └── resources/
│           └── database-schema.sql                      # Database schema
├── config/
│   └── application.properties                           # Configuration
└── README.md
```

## Technical Debt Metrics

### Complexity
- **Cyclomatic Complexity**: High (15+ in main method)
- **Nested Depth**: 4+ levels
- **Method Length**: 200+ lines in main approval method
- **Class Coupling**: High (direct database dependencies)

### Maintainability Issues
- **Change Impact**: Modifying one rule requires code changes in multiple places
- **Testing Difficulty**: Cannot test without database
- **Deployment Risk**: No rollback capability for rule changes
- **Documentation**: Business rules not clearly documented

## Dependencies
- Java 8+
- MySQL JDBC Driver
- MySQL Database

## Setup (Not Recommended - Legacy System)
```bash
# Create database
mysql -u root -p < src/main/resources/database-schema.sql

# Compile
javac -d bin src/main/java/com/legacy/credit/*.java

# Run (example)
java -cp bin:lib/mysql-connector.jar com.legacy.credit.CreditApprovalService
```

## Why This Needs Modernization

### Business Impact
- **Slow Time-to-Market**: Changing a business rule takes 2+ weeks
- **High Risk**: No testing means production bugs
- **No Flexibility**: Cannot A/B test different rules
- **Poor Audit Trail**: Difficult to track rule changes
- **Scalability Issues**: Cannot handle high load

### Technical Impact
- **Maintenance Cost**: High due to complexity
- **Developer Productivity**: Low due to tight coupling
- **Quality Issues**: No automated testing
- **Deployment Risk**: Manual deployment process
- **Monitoring**: No visibility into system behavior

## Modernization Goals
1. Extract business rules into declarative format
2. Implement clean architecture with proper separation
3. Add comprehensive testing
4. Externalize configuration
5. Add observability and monitoring
6. Enable feature flags for A/B testing
7. Implement CI/CD pipeline
8. Add API documentation
9. Improve error handling and logging
10. Enable horizontal scaling

## Demo Scenario
This legacy system will be analyzed and modernized to demonstrate:
- Business rule extraction
- Logic visualization
- Rule modification (700 → 680 credit score threshold)
- Modern microservice generation (Quarkus)
- Automated testing
- Documentation generation
- Impact analysis

---

**Note**: This is intentionally bad code for demonstration purposes. Do not use these patterns in production systems!