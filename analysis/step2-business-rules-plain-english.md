# Credit Approval Business Rules - Plain English Documentation

**Generated:** 2026-04-30  
**Source System:** Legacy Credit Approval System  
**Purpose:** Human-readable business rules for stakeholder review

---

## Overview

This document describes the business rules used to evaluate loan applications. These rules determine whether an applicant is approved or rejected, and what interest rate they receive.

---

## Core Approval Rules

### Rule 1: Minimum Credit Score
**Category:** Credit Assessment  
**Priority:** HIGH

**Condition:**  
The applicant's credit score must be at least **700 points**.

**Action:**  
- If credit score is **below 700**: Application is **REJECTED**
- If credit score is **700 or above**: Continue to next evaluation step

**Business Impact:**  
This rule affects approximately 30% of applicants. It is the most frequently modified rule based on market conditions.

**Current Threshold:** 700 points

---

### Rule 2: Minimum Annual Income
**Category:** Income Verification  
**Priority:** HIGH

**Condition:**  
The applicant's annual income must be at least **$30,000**.

**Action:**  
- If annual income is **below $30,000**: Application is **REJECTED**
- If annual income is **$30,000 or above**: Continue to next evaluation step

**Business Impact:**  
This rule affects approximately 15% of applicants. It ensures basic financial capacity.

**Current Threshold:** $30,000 per year

---

### Rule 3: Maximum Debt-to-Income Ratio
**Category:** Debt Assessment  
**Priority:** HIGH (Regulatory Requirement)

**Condition:**  
The applicant's monthly debt payments cannot exceed **43%** of their monthly income.

**Calculation:**  
```
Monthly Income = Annual Income ÷ 12
Debt-to-Income Ratio = Monthly Debt ÷ Monthly Income
```

**Action:**  
- If DTI is **above 43%**: Application is **REJECTED**
- If DTI is **43% or below**: Continue to next evaluation step

**Business Impact:**  
This is a regulatory requirement and affects loan affordability assessment. High business impact.

**Current Threshold:** 43% (0.43)

---

### Rule 4: Minimum Employment Duration
**Category:** Employment Stability  
**Priority:** MEDIUM

**Condition:**  
The applicant must have been continuously employed for at least **24 months** (2 years).

**Action:**  
- If employment duration is **less than 24 months**: Application is **REJECTED**
- If employment duration is **24 months or more**: Continue to next evaluation step

**Business Impact:**  
This rule affects approximately 20% of applicants. It ensures income stability.

**Current Threshold:** 24 months

---

### Rule 5: Maximum Loan-to-Value Ratio
**Category:** Collateral Assessment  
**Priority:** HIGH

**Condition:**  
The loan amount cannot exceed **80%** of the property value.

**Calculation:**  
```
Loan-to-Value Ratio = Loan Amount ÷ Property Value
```

**Action:**  
- If LTV is **above 80%**: Application is **REJECTED**
- If LTV is **80% or below**: Continue to next evaluation step

**Business Impact:**  
Critical for risk management. Ensures adequate collateral coverage.

**Current Threshold:** 80% (0.80)

---

## Special Employment Rules

### Rule 6: Self-Employed Credit Score Requirement
**Category:** Employment Type Rules  
**Priority:** MEDIUM

**Condition:**  
If the applicant is **self-employed**, their credit score must be at least **720 points** (higher than the standard 700).

**Action:**  
- If self-employed with credit score **below 720**: Application is **REJECTED**
- If self-employed with credit score **720 or above**: Continue to next evaluation step

**Business Impact:**  
Affects approximately 10% of applicants. Mitigates higher risk associated with self-employment.

**Current Threshold:** 720 points (for self-employed)

---

### Rule 7: Self-Employed Employment Duration
**Category:** Employment Type Rules  
**Priority:** MEDIUM

**Condition:**  
If the applicant is **self-employed**, they must have been in business for at least **36 months** (3 years), instead of the standard 24 months.

**Action:**  
- If self-employed with business duration **less than 36 months**: Application is **REJECTED**
- If self-employed with business duration **36 months or more**: Continue to next evaluation step

**Business Impact:**  
Ensures business stability for self-employed applicants.

**Current Threshold:** 36 months (for self-employed)

---

## Credit History Rules

### Rule 8: Bankruptcy Waiting Period
**Category:** Credit History  
**Priority:** HIGH (Regulatory Requirement)

**Condition:**  
If the applicant has a previous bankruptcy, it must have been discharged at least **7 years ago**.

**Action:**  
- If bankruptcy occurred **within the last 7 years**: Application is **REJECTED**
- If bankruptcy occurred **7 or more years ago** (or no bankruptcy): Continue to next evaluation step

**Business Impact:**  
Regulatory requirement. Protects against high-risk applicants.

**Current Threshold:** 7 years

---

### Rule 9: Foreclosure Disqualification
**Category:** Credit History  
**Priority:** HIGH

**Condition:**  
The applicant must **NOT** have any previous foreclosure on their record.

**Action:**  
- If applicant has **any foreclosure history**: Application is **AUTOMATICALLY REJECTED**
- If applicant has **no foreclosure history**: Continue to next evaluation step

**Business Impact:**  
Zero tolerance policy for foreclosures. High risk management priority.

**Current Threshold:** Zero tolerance (any foreclosure = rejection)

---

### Rule 10: Maximum Late Payments
**Category:** Payment History  
**Priority:** MEDIUM

**Condition:**  
The applicant can have no more than **2 late payments** in the last 12 months.

**Action:**  
- If late payments are **more than 2**: Application is **REJECTED**
- If late payments are **2 or fewer**: Continue to next evaluation step

**Business Impact:**  
Affects approximately 12% of applicants. Indicates payment reliability.

**Current Threshold:** 2 late payments maximum

---

## High-Value Loan Rules

### Rule 11: High-Value Loan Credit Score
**Category:** High-Value Loans (>$500,000)  
**Priority:** HIGH

**Condition:**  
For loans **over $500,000**, the applicant's credit score must be at least **740 points** (higher than the standard 700).

**Action:**  
- If loan is over $500,000 and credit score is **below 740**: Application is **REJECTED**
- If loan is over $500,000 and credit score is **740 or above**: Continue to next evaluation step

**Business Impact:**  
Manages risk for large loan amounts. Ensures higher creditworthiness for substantial lending.

**Current Threshold:** 740 points (for loans >$500,000)

---

### Rule 12: High-Value Loan DTI Requirement
**Category:** High-Value Loans (>$500,000)  
**Priority:** HIGH

**Condition:**  
For loans **over $500,000**, the debt-to-income ratio must be **below 36%** (stricter than the standard 43%).

**Action:**  
- If loan is over $500,000 and DTI is **above 36%**: Application is **REJECTED**
- If loan is over $500,000 and DTI is **36% or below**: Continue to next evaluation step

**Business Impact:**  
Ensures stronger financial position for large loans. Risk mitigation for high-value lending.

**Current Threshold:** 36% (0.36) for loans >$500,000

---

## Interest Rate Calculation Rules

Once an application passes all approval rules, the interest rate is calculated based on the following factors:

### Rule 13: Excellent Credit Discount
**Category:** Interest Rate Calculation  
**Priority:** LOW

**Condition:**  
If credit score is **800 or above**

**Action:**  
Apply a **0.5% discount** from the base interest rate

**Example:**  
Base rate 3.5% → Final rate 3.0%

---

### Rule 14: Very Good Credit Discount
**Category:** Interest Rate Calculation  
**Priority:** LOW

**Condition:**  
If credit score is **between 760 and 799**

**Action:**  
Apply a **0.25% discount** from the base interest rate

**Example:**  
Base rate 3.5% → Final rate 3.25%

---

### Rule 15: Good Credit Premium
**Category:** Interest Rate Calculation  
**Priority:** LOW

**Condition:**  
If credit score is **between 700 and 719**

**Action:**  
Apply a **0.25% premium** to the base interest rate

**Example:**  
Base rate 3.5% → Final rate 3.75%

---

### Rule 16: High LTV Adjustment
**Category:** Interest Rate Calculation  
**Priority:** LOW

**Condition:**  
If loan-to-value ratio is **above 80%**

**Action:**  
Add **0.5%** to the interest rate

**Note:** This scenario is rare since LTV >80% typically results in rejection (Rule 5)

---

### Rule 17: Moderate LTV Adjustment
**Category:** Interest Rate Calculation  
**Priority:** LOW

**Condition:**  
If loan-to-value ratio is **between 70% and 80%**

**Action:**  
Add **0.25%** to the interest rate

**Example:**  
If base rate is 3.5% and LTV is 75%, add 0.25% → 3.75%

---

## Decision Flow Summary

The system evaluates applications in the following order:

1. **Fetch applicant data** from database
2. **Check credit score** ≥ 700 (Rule 1)
3. **Check annual income** ≥ $30,000 (Rule 2)
4. **Calculate and check DTI** ≤ 43% (Rule 3)
5. **Check employment duration** ≥ 24 months (Rule 4)
6. **If self-employed**: Apply additional checks (Rules 6-7)
7. **Check LTV ratio** ≤ 80% (Rule 5)
8. **Check bankruptcy** ≥ 7 years ago (Rule 8)
9. **Check foreclosure** = none (Rule 9)
10. **Check late payments** ≤ 2 (Rule 10)
11. **If high-value loan** (>$500k): Apply additional checks (Rules 11-12)
12. **Calculate interest rate** using Rules 13-17
13. **Log decision** for audit trail
14. **Store approval** in database
15. **Return decision** to applicant

**Any rejection at any step immediately stops the process and returns a rejection.**

---

## Key Thresholds Summary

| Rule | Threshold | Can Be Modified |
|------|-----------|-----------------|
| Credit Score | 700 | ✅ Yes (frequently) |
| Annual Income | $30,000 | ✅ Yes (occasionally) |
| DTI Ratio | 43% | ⚠️ Regulatory limit |
| Employment Duration | 24 months | ✅ Yes (occasionally) |
| LTV Ratio | 80% | ✅ Yes (market dependent) |
| Self-Employed Credit Score | 720 | ✅ Yes |
| Self-Employed Employment | 36 months | ✅ Yes |
| Bankruptcy Period | 7 years | ⚠️ Regulatory limit |
| Foreclosure | Zero tolerance | ⚠️ Policy decision |
| Late Payments | 2 maximum | ✅ Yes |
| High-Value Loan Credit | 740 | ✅ Yes |
| High-Value Loan DTI | 36% | ✅ Yes |

---

## Proposed Change Example

**Current Rule:** Credit score must be ≥ 700  
**Proposed Change:** Credit score must be ≥ 680

**Impact Analysis:**
- **Additional Approvals:** Estimated 15% increase in approvals
- **Revenue Impact:** Approximately $125,000 per month
- **Risk Increase:** Estimated 2.3% increase in default risk
- **Market Expansion:** Opens market to 680-699 credit score segment

**Recommendation:** Implement with enhanced monitoring and consider higher interest rates for 680-699 segment to offset risk.

---

## Notes for Business Stakeholders

1. **Regulatory Rules** (marked with ⚠️) require legal review before modification
2. **High-Priority Rules** affect the most applicants and have the highest business impact
3. **Interest Rate Rules** can be adjusted frequently based on market conditions
4. All rule changes should be:
   - Documented with business justification
   - Tested thoroughly before deployment
   - Monitored for impact after implementation
   - Reversible if negative impact is observed

---

**Document Version:** 1.0  
**Last Updated:** 2026-04-30  
**Next Review Date:** 2026-07-30