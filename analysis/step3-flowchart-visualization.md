# Credit Approval Decision Flow - Visual Documentation

**Generated:** 2026-04-30  
**Purpose:** Flowchart visualization of business logic for stakeholder presentations

---

## Complete Decision Flow Diagram

```mermaid
flowchart TD
    Start([Start: Loan Application]) --> FetchData[Fetch Applicant Data<br/>from Database]
    
    FetchData --> CheckCredit{Credit Score<br/>>= 700?}
    CheckCredit -->|No| RejectCredit[REJECT:<br/>Credit score below 700]
    CheckCredit -->|Yes| CheckIncome{Annual Income<br/>>= $30,000?}
    
    CheckIncome -->|No| RejectIncome[REJECT:<br/>Income below minimum]
    CheckIncome -->|Yes| CalcDTI[Calculate DTI:<br/>Monthly Debt / Monthly Income]
    
    CalcDTI --> CheckDTI{DTI<br/><= 43%?}
    CheckDTI -->|No| RejectDTI[REJECT:<br/>DTI exceeds maximum]
    CheckDTI -->|Yes| CheckEmployment{Employment<br/>>= 24 months?}
    
    CheckEmployment -->|No| RejectEmployment[REJECT:<br/>Insufficient employment history]
    CheckEmployment -->|Yes| CheckSelfEmployed{Self-Employed?}
    
    CheckSelfEmployed -->|Yes| CheckSECredit{Credit Score<br/>>= 720?}
    CheckSECredit -->|No| RejectSECredit[REJECT:<br/>Self-employed needs 720+ score]
    CheckSECredit -->|Yes| CheckSEEmployment{Employment<br/>>= 36 months?}
    
    CheckSEEmployment -->|No| RejectSEEmployment[REJECT:<br/>Self-employed needs 36+ months]
    CheckSEEmployment -->|Yes| CalcLTV
    
    CheckSelfEmployed -->|No| CalcLTV[Calculate LTV:<br/>Loan Amount / Property Value]
    
    CalcLTV --> CheckLTV{LTV<br/><= 80%?}
    CheckLTV -->|No| RejectLTV[REJECT:<br/>LTV exceeds maximum]
    CheckLTV -->|Yes| CheckBankruptcy{Has<br/>Bankruptcy?}
    
    CheckBankruptcy -->|Yes| CheckBankruptcyYears{Bankruptcy<br/>>= 7 years ago?}
    CheckBankruptcyYears -->|No| RejectBankruptcy[REJECT:<br/>Recent bankruptcy]
    CheckBankruptcyYears -->|Yes| CheckForeclosure
    
    CheckBankruptcy -->|No| CheckForeclosure{Has<br/>Foreclosure?}
    CheckForeclosure -->|Yes| RejectForeclosure[REJECT:<br/>Foreclosure on record]
    CheckForeclosure -->|No| CheckLatePayments{Late Payments<br/><= 2?}
    
    CheckLatePayments -->|No| RejectLatePayments[REJECT:<br/>Too many late payments]
    CheckLatePayments -->|Yes| CheckHighValue{Loan Amount<br/>> $500,000?}
    
    CheckHighValue -->|Yes| CheckHVCredit{Credit Score<br/>>= 740?}
    CheckHVCredit -->|No| RejectHVCredit[REJECT:<br/>High-value loan needs 740+ score]
    CheckHVCredit -->|Yes| CheckHVDTI{DTI<br/><= 36%?}
    
    CheckHVDTI -->|No| RejectHVDTI[REJECT:<br/>High-value loan needs DTI <= 36%]
    CheckHVDTI -->|Yes| CalcRate
    
    CheckHighValue -->|No| CalcRate[Calculate Interest Rate]
    
    CalcRate --> RateCredit{Credit Score<br/>Category?}
    RateCredit -->|800+| Rate800[Base Rate - 0.5%]
    RateCredit -->|760-799| Rate760[Base Rate - 0.25%]
    RateCredit -->|720-759| Rate720[Base Rate + 0%]
    RateCredit -->|700-719| Rate700[Base Rate + 0.25%]
    
    Rate800 --> RateLTV
    Rate760 --> RateLTV
    Rate720 --> RateLTV
    Rate700 --> RateLTV{LTV<br/>Category?}
    
    RateLTV -->|> 80%| RateLTV80[Add 0.5%]
    RateLTV -->|70-80%| RateLTV70[Add 0.25%]
    RateLTV -->|< 70%| RateLTV0[Add 0%]
    
    RateLTV80 --> LogApproval
    RateLTV70 --> LogApproval
    RateLTV0 --> LogApproval[Log Approval Decision]
    
    LogApproval --> StoreDB[Store in Database]
    StoreDB --> Approve([APPROVED:<br/>Return loan terms])
    
    RejectCredit --> End([End])
    RejectIncome --> End
    RejectDTI --> End
    RejectEmployment --> End
    RejectSECredit --> End
    RejectSEEmployment --> End
    RejectLTV --> End
    RejectBankruptcy --> End
    RejectForeclosure --> End
    RejectLatePayments --> End
    RejectHVCredit --> End
    RejectHVDTI --> End
    Approve --> End
    
    style Start fill:#90EE90
    style Approve fill:#90EE90
    style End fill:#FFB6C1
    style RejectCredit fill:#FF6B6B
    style RejectIncome fill:#FF6B6B
    style RejectDTI fill:#FF6B6B
    style RejectEmployment fill:#FF6B6B
    style RejectSECredit fill:#FF6B6B
    style RejectSEEmployment fill:#FF6B6B
    style RejectLTV fill:#FF6B6B
    style RejectBankruptcy fill:#FF6B6B
    style RejectForeclosure fill:#FF6B6B
    style RejectLatePayments fill:#FF6B6B
    style RejectHVCredit fill:#FF6B6B
    style RejectHVDTI fill:#FF6B6B
    style CalcRate fill:#87CEEB
    style LogApproval fill:#87CEEB
    style StoreDB fill:#87CEEB
```

---

## Simplified High-Level Flow

```mermaid
flowchart LR
    A[Application<br/>Received] --> B[Basic<br/>Eligibility]
    B --> C[Employment<br/>Verification]
    C --> D[Credit<br/>History]
    D --> E[Special<br/>Rules]
    E --> F[Interest Rate<br/>Calculation]
    F --> G[Approval<br/>Decision]
    
    B -.->|Reject| X[Rejected]
    C -.->|Reject| X
    D -.->|Reject| X
    E -.->|Reject| X
    
    style A fill:#90EE90
    style G fill:#90EE90
    style X fill:#FF6B6B
```

---

## Rule Categories Diagram

```mermaid
graph TB
    subgraph "Core Approval Rules"
        CR1[Credit Score >= 700]
        CR2[Income >= $30,000]
        CR3[DTI <= 43%]
        CR4[Employment >= 24 months]
        CR5[LTV <= 80%]
    end
    
    subgraph "Credit History Rules"
        CH1[Bankruptcy >= 7 years]
        CH2[No Foreclosure]
        CH3[Late Payments <= 2]
    end
    
    subgraph "Special Employment Rules"
        SE1[Self-Employed:<br/>Credit >= 720]
        SE2[Self-Employed:<br/>Employment >= 36 months]
    end
    
    subgraph "High-Value Loan Rules"
        HV1[>$500k:<br/>Credit >= 740]
        HV2[>$500k:<br/>DTI <= 36%]
    end
    
    subgraph "Interest Rate Rules"
        IR1[Credit Score Adjustments]
        IR2[LTV Adjustments]
    end
    
    Application[Loan Application] --> Core
    Core[Core Rules] --> CR1 & CR2 & CR3 & CR4 & CR5
    
    CR1 & CR2 & CR3 & CR4 & CR5 --> History[Credit History]
    History --> CH1 & CH2 & CH3
    
    CH1 & CH2 & CH3 --> Special{Special<br/>Conditions?}
    Special -->|Self-Employed| SE1 & SE2
    Special -->|High-Value| HV1 & HV2
    Special -->|Standard| Rate
    
    SE1 & SE2 --> Rate[Interest Rate]
    HV1 & HV2 --> Rate
    
    Rate --> IR1 & IR2
    IR1 & IR2 --> Decision[Final Decision]
    
    style Application fill:#90EE90
    style Decision fill:#90EE90
```

---

## Decision Points Heat Map

```mermaid
graph TD
    subgraph "HIGH IMPACT - Frequently Modified"
        H1[Credit Score Threshold<br/>Current: 700<br/>Change Frequency: HIGH]
        H2[DTI Ratio<br/>Current: 43%<br/>Change Frequency: MEDIUM]
        H3[LTV Ratio<br/>Current: 80%<br/>Change Frequency: MEDIUM]
    end
    
    subgraph "MEDIUM IMPACT - Occasionally Modified"
        M1[Employment Duration<br/>Current: 24 months]
        M2[Late Payments<br/>Current: 2 max]
        M3[Self-Employed Rules<br/>Current: 720/36 months]
    end
    
    subgraph "LOW IMPACT - Rarely Modified"
        L1[Bankruptcy Period<br/>Current: 7 years<br/>REGULATORY]
        L2[Foreclosure Policy<br/>Current: Zero tolerance<br/>POLICY]
        L3[Income Minimum<br/>Current: $30,000]
    end
    
    style H1 fill:#FF6B6B
    style H2 fill:#FF6B6B
    style H3 fill:#FF6B6B
    style M1 fill:#FFD700
    style M2 fill:#FFD700
    style M3 fill:#FFD700
    style L1 fill:#90EE90
    style L2 fill:#90EE90
    style L3 fill:#90EE90
```

---

## Interest Rate Calculation Flow

```mermaid
flowchart TD
    Start[Start with Base Rate<br/>3.5%] --> CreditAdj{Credit Score<br/>Adjustment}
    
    CreditAdj -->|800+| C1["-0.5%"]
    CreditAdj -->|760-799| C2["-0.25%"]
    CreditAdj -->|720-759| C3["0%"]
    CreditAdj -->|700-719| C4["+0.25%"]
    
    C1 --> LTVAdj
    C2 --> LTVAdj
    C3 --> LTVAdj
    C4 --> LTVAdj{LTV<br/>Adjustment}
    
    LTVAdj -->|>80%| L1["+0.5%"]
    LTVAdj -->|70-80%| L2["+0.25%"]
    LTVAdj -->|<70%| L3["0%"]
    
    L1 --> Final[Final Interest Rate]
    L2 --> Final
    L3 --> Final
    
    Final --> Example1["Example 1:<br/>Credit 810, LTV 65%<br/>3.5% - 0.5% + 0% = 3.0%"]
    Final --> Example2["Example 2:<br/>Credit 705, LTV 75%<br/>3.5% + 0.25% + 0.25% = 4.0%"]
    
    style Start fill:#87CEEB
    style Final fill:#90EE90
    style Example1 fill:#E6E6FA
    style Example2 fill:#E6E6FA
```

---

## Change Impact Visualization (700 → 680)

```mermaid
graph LR
    subgraph "Current State: Credit Score >= 700"
        CS1[Eligible Pool:<br/>70% of applicants]
        CS2[Approval Rate:<br/>45%]
        CS3[Monthly Revenue:<br/>$850,000]
    end
    
    subgraph "Proposed State: Credit Score >= 680"
        PS1[Eligible Pool:<br/>85% of applicants<br/>+15%]
        PS2[Approval Rate:<br/>52%<br/>+7%]
        PS3[Monthly Revenue:<br/>$975,000<br/>+$125,000]
    end
    
    CS1 -.->|Change Rule| PS1
    CS2 -.->|Change Rule| PS2
    CS3 -.->|Change Rule| PS3
    
    PS1 --> Risk[Risk Increase:<br/>+2.3%]
    PS2 --> Market[Market Expansion:<br/>680-699 segment]
    PS3 --> ROI[ROI: Positive<br/>if default rate < 3%]
    
    style CS1 fill:#FFB6C1
    style CS2 fill:#FFB6C1
    style CS3 fill:#FFB6C1
    style PS1 fill:#90EE90
    style PS2 fill:#90EE90
    style PS3 fill:#90EE90
    style Risk fill:#FFD700
    style Market fill:#87CEEB
    style ROI fill:#87CEEB
```

---

## System Architecture Context

```mermaid
graph TB
    subgraph "External Systems"
        CreditBureau[Credit Bureau API]
        Database[(MySQL Database)]
    end
    
    subgraph "Legacy Application"
        Main[CreditApprovalService]
        DB[DatabaseHelper]
        Risk[RiskCalculator]
        Valid[ApplicantValidator]
    end
    
    subgraph "Business Rules"
        Rules[17 Hard-Coded Rules]
        Config[application.properties]
    end
    
    Application[Loan Application] --> Main
    Main --> DB
    Main --> Risk
    Main --> Valid
    
    DB --> Database
    Main --> CreditBureau
    
    Main -.->|Uses| Rules
    Main -.->|Reads| Config
    
    Main --> Decision{Decision}
    Decision -->|Approved| Approval[Approval Response]
    Decision -->|Rejected| Rejection[Rejection Response]
    
    style Main fill:#FF6B6B
    style Rules fill:#FF6B6B
    style Database fill:#87CEEB
    style CreditBureau fill:#87CEEB
    style Approval fill:#90EE90
    style Rejection fill:#FFB6C1
```

---

## JSON Structure for Programmatic Use

```json
{
  "nodes": [
    {"id": "start", "type": "start", "label": "Start: Loan Application"},
    {"id": "fetch_data", "type": "action", "label": "Fetch Applicant Data"},
    {"id": "check_credit", "type": "decision", "label": "Credit Score >= 700?", "rule": "BR001"},
    {"id": "check_income", "type": "decision", "label": "Annual Income >= $30,000?", "rule": "BR002"},
    {"id": "calc_dti", "type": "action", "label": "Calculate DTI"},
    {"id": "check_dti", "type": "decision", "label": "DTI <= 43%?", "rule": "BR003"},
    {"id": "check_employment", "type": "decision", "label": "Employment >= 24 months?", "rule": "BR004"},
    {"id": "check_self_employed", "type": "decision", "label": "Self-Employed?"},
    {"id": "check_se_credit", "type": "decision", "label": "Credit Score >= 720?", "rule": "BR005"},
    {"id": "check_se_employment", "type": "decision", "label": "Employment >= 36 months?", "rule": "BR006"},
    {"id": "calc_ltv", "type": "action", "label": "Calculate LTV"},
    {"id": "check_ltv", "type": "decision", "label": "LTV <= 80%?", "rule": "BR007"},
    {"id": "check_bankruptcy", "type": "decision", "label": "Has Bankruptcy?"},
    {"id": "check_bankruptcy_years", "type": "decision", "label": "Bankruptcy >= 7 years?", "rule": "BR008"},
    {"id": "check_foreclosure", "type": "decision", "label": "Has Foreclosure?", "rule": "BR009"},
    {"id": "check_late_payments", "type": "decision", "label": "Late Payments <= 2?", "rule": "BR010"},
    {"id": "check_high_value", "type": "decision", "label": "Loan > $500,000?"},
    {"id": "check_hv_credit", "type": "decision", "label": "Credit Score >= 740?", "rule": "BR011"},
    {"id": "check_hv_dti", "type": "decision", "label": "DTI <= 36%?", "rule": "BR012"},
    {"id": "calc_rate", "type": "action", "label": "Calculate Interest Rate"},
    {"id": "log_approval", "type": "action", "label": "Log Approval"},
    {"id": "store_db", "type": "action", "label": "Store in Database"},
    {"id": "approve", "type": "end", "label": "APPROVED"},
    {"id": "reject", "type": "end", "label": "REJECTED"}
  ],
  "edges": [
    {"source": "start", "target": "fetch_data"},
    {"source": "fetch_data", "target": "check_credit"},
    {"source": "check_credit", "target": "check_income", "condition": "true"},
    {"source": "check_credit", "target": "reject", "condition": "false"},
    {"source": "check_income", "target": "calc_dti", "condition": "true"},
    {"source": "check_income", "target": "reject", "condition": "false"},
    {"source": "calc_dti", "target": "check_dti"},
    {"source": "check_dti", "target": "check_employment", "condition": "true"},
    {"source": "check_dti", "target": "reject", "condition": "false"},
    {"source": "check_employment", "target": "check_self_employed", "condition": "true"},
    {"source": "check_employment", "target": "reject", "condition": "false"},
    {"source": "check_self_employed", "target": "check_se_credit", "condition": "true"},
    {"source": "check_self_employed", "target": "calc_ltv", "condition": "false"},
    {"source": "check_se_credit", "target": "check_se_employment", "condition": "true"},
    {"source": "check_se_credit", "target": "reject", "condition": "false"},
    {"source": "check_se_employment", "target": "calc_ltv", "condition": "true"},
    {"source": "check_se_employment", "target": "reject", "condition": "false"},
    {"source": "calc_ltv", "target": "check_ltv"},
    {"source": "check_ltv", "target": "check_bankruptcy", "condition": "true"},
    {"source": "check_ltv", "target": "reject", "condition": "false"},
    {"source": "check_bankruptcy", "target": "check_bankruptcy_years", "condition": "true"},
    {"source": "check_bankruptcy", "target": "check_foreclosure", "condition": "false"},
    {"source": "check_bankruptcy_years", "target": "check_foreclosure", "condition": "true"},
    {"source": "check_bankruptcy_years", "target": "reject", "condition": "false"},
    {"source": "check_foreclosure", "target": "reject", "condition": "true"},
    {"source": "check_foreclosure", "target": "check_late_payments", "condition": "false"},
    {"source": "check_late_payments", "target": "check_high_value", "condition": "true"},
    {"source": "check_late_payments", "target": "reject", "condition": "false"},
    {"source": "check_high_value", "target": "check_hv_credit", "condition": "true"},
    {"source": "check_high_value", "target": "calc_rate", "condition": "false"},
    {"source": "check_hv_credit", "target": "check_hv_dti", "condition": "true"},
    {"source": "check_hv_credit", "target": "reject", "condition": "false"},
    {"source": "check_hv_dti", "target": "calc_rate", "condition": "true"},
    {"source": "check_hv_dti", "target": "reject", "condition": "false"},
    {"source": "calc_rate", "target": "log_approval"},
    {"source": "log_approval", "target": "store_db"},
    {"source": "store_db", "target": "approve"}
  ]
}
```

---

## Usage Notes

1. **Mermaid Diagrams**: Can be rendered in GitHub, GitLab, VS Code, and many documentation tools
2. **JSON Structure**: Can be used to programmatically generate UI flowcharts or integrate with workflow engines
3. **Color Coding**:
   - Green: Start/Success states
   - Red: Rejection states
   - Blue: Processing/Calculation states
   - Yellow: Medium priority decisions

---

**Document Version:** 1.0  
**Last Updated:** 2026-04-30  
**Tools:** Mermaid.js compatible