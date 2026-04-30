package com.modern.credit.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for Credit Approval REST API
 */
@QuarkusTest
@DisplayName("Credit Approval API Tests")
class CreditApprovalResourceTest {
    
    @Test
    @DisplayName("Should approve valid application")
    void shouldApproveValidApplication() {
        String requestBody = """
            {
              "applicantId": "TEST001",
              "creditScore": 720,
              "annualIncome": 75000,
              "monthlyDebt": 2000,
              "employmentMonths": 36,
              "employmentType": "FULL_TIME",
              "loanAmount": 250000,
              "propertyValue": 320000,
              "hasBankruptcy": false,
              "bankruptcyYears": 0,
              "hasForeclosure": false,
              "latePayments": 1
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/v1/credit/approve")
        .then()
            .statusCode(200)
            .body("status", equalTo("APPROVED"))
            .body("applicantId", equalTo("TEST001"))
            .body("interestRate", notNullValue())
            .body("riskScore", notNullValue())
            .body("riskCategory", notNullValue());
    }
    
    @Test
    @DisplayName("Should reject application with low credit score")
    void shouldRejectLowCreditScore() {
        String requestBody = """
            {
              "applicantId": "TEST002",
              "creditScore": 650,
              "annualIncome": 75000,
              "monthlyDebt": 2000,
              "employmentMonths": 36,
              "employmentType": "FULL_TIME",
              "loanAmount": 250000,
              "propertyValue": 320000,
              "hasBankruptcy": false,
              "bankruptcyYears": 0,
              "hasForeclosure": false,
              "latePayments": 1
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/v1/credit/approve")
        .then()
            .statusCode(200)
            .body("status", equalTo("REJECTED"))
            .body("reasons", hasSize(greaterThan(0)))
            .body("reasons[0]", containsString("Credit score"));
    }
    
    @Test
    @DisplayName("Should approve application at new threshold (680)")
    void shouldApproveAtNewThreshold() {
        String requestBody = """
            {
              "applicantId": "TEST003",
              "creditScore": 680,
              "annualIncome": 75000,
              "monthlyDebt": 2000,
              "employmentMonths": 36,
              "employmentType": "FULL_TIME",
              "loanAmount": 250000,
              "propertyValue": 320000,
              "hasBankruptcy": false,
              "bankruptcyYears": 0,
              "hasForeclosure": false,
              "latePayments": 1
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/v1/credit/approve")
        .then()
            .statusCode(200)
            .body("status", equalTo("APPROVED"));
    }
    
    @Test
    @DisplayName("Should reject application just below threshold (679)")
    void shouldRejectBelowThreshold() {
        String requestBody = """
            {
              "applicantId": "TEST004",
              "creditScore": 679,
              "annualIncome": 75000,
              "monthlyDebt": 2000,
              "employmentMonths": 36,
              "employmentType": "FULL_TIME",
              "loanAmount": 250000,
              "propertyValue": 320000,
              "hasBankruptcy": false,
              "bankruptcyYears": 0,
              "hasForeclosure": false,
              "latePayments": 1
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/v1/credit/approve")
        .then()
            .statusCode(200)
            .body("status", equalTo("REJECTED"));
    }
    
    @Test
    @DisplayName("Should return 400 for invalid request (missing required field)")
    void shouldReturn400ForInvalidRequest() {
        String requestBody = """
            {
              "applicantId": "TEST005",
              "annualIncome": 75000
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/v1/credit/approve")
        .then()
            .statusCode(400);
    }
    
    @Test
    @DisplayName("Should return 400 for invalid credit score")
    void shouldReturn400ForInvalidCreditScore() {
        String requestBody = """
            {
              "applicantId": "TEST006",
              "creditScore": 900,
              "annualIncome": 75000,
              "monthlyDebt": 2000,
              "employmentMonths": 36,
              "employmentType": "FULL_TIME",
              "loanAmount": 250000,
              "propertyValue": 320000,
              "hasBankruptcy": false,
              "bankruptcyYears": 0,
              "hasForeclosure": false,
              "latePayments": 1
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/v1/credit/approve")
        .then()
            .statusCode(400);
    }
    
    @Test
    @DisplayName("Should handle high-value loan correctly")
    void shouldHandleHighValueLoan() {
        String requestBody = """
            {
              "applicantId": "TEST007",
              "creditScore": 760,
              "annualIncome": 200000,
              "monthlyDebt": 5000,
              "employmentMonths": 60,
              "employmentType": "FULL_TIME",
              "loanAmount": 600000,
              "propertyValue": 800000,
              "hasBankruptcy": false,
              "bankruptcyYears": 0,
              "hasForeclosure": false,
              "latePayments": 0
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/v1/credit/approve")
        .then()
            .statusCode(200)
            .body("status", equalTo("APPROVED"));
    }
    
    @Test
    @DisplayName("Should handle self-employed applicant correctly")
    void shouldHandleSelfEmployed() {
        String requestBody = """
            {
              "applicantId": "TEST008",
              "creditScore": 750,
              "annualIncome": 90000,
              "monthlyDebt": 2500,
              "employmentMonths": 48,
              "employmentType": "SELF_EMPLOYED",
              "loanAmount": 300000,
              "propertyValue": 400000,
              "hasBankruptcy": false,
              "bankruptcyYears": 0,
              "hasForeclosure": false,
              "latePayments": 0
            }
            """;
        
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/v1/credit/approve")
        .then()
            .statusCode(200)
            .body("status", equalTo("APPROVED"));
    }
    
    @Test
    @DisplayName("Health check should return UP")
    void healthCheckShouldReturnUp() {
        given()
        .when()
            .get("/api/v1/credit/health")
        .then()
            .statusCode(200)
            .body("status", equalTo("UP"));
    }
}

// Made with Bob
