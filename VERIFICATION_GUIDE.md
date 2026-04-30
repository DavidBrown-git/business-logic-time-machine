# Verification Guide: How to Check Everything Works

This guide provides step-by-step instructions to verify that all components of the Business Logic Time Machine project are working correctly.

---

## Table of Contents

1. [Quick Health Check](#quick-health-check)
2. [Verify Project Structure](#verify-project-structure)
3. [Test Modern Service Locally](#test-modern-service-locally)
4. [Test with Docker](#test-with-docker)
5. [Verify All Features](#verify-all-features)
6. [Run Complete Test Suite](#run-complete-test-suite)
7. [Check Documentation](#check-documentation)
8. [Troubleshooting](#troubleshooting)

---

## Quick Health Check

### 1. Verify All Files Exist

Run this command in the project root:

```bash
# Windows PowerShell
Get-ChildItem -Recurse -File | Measure-Object | Select-Object Count

# Expected: 40+ files
```

```bash
# Linux/Mac
find . -type f | wc -l

# Expected: 40+ files
```

### 2. Check Key Files

```bash
# Windows PowerShell
Test-Path README.md
Test-Path docker-compose.yml
Test-Path DEPLOYMENT_GUIDE.md
Test-Path modern-quarkus-service/pom.xml
Test-Path modern-quarkus-service/Dockerfile

# All should return: True
```

```bash
# Linux/Mac
ls -la README.md docker-compose.yml DEPLOYMENT_GUIDE.md \
  modern-quarkus-service/pom.xml modern-quarkus-service/Dockerfile

# All files should be listed
```

---

## Verify Project Structure

### Check Directory Structure

```bash
# Windows PowerShell
tree /F /A

# Linux/Mac
tree -L 3
```

**Expected structure:**
```
business-logic-time-machine/
├── analysis/                      ✓ 6 files
├── legacy-credit-system/          ✓ 7 files
├── modern-quarkus-service/        ✓ 13+ files
├── monitoring/                    ✓ 2 files
├── k8s/                          ✓ 1 file
├── .github/workflows/            ✓ 1 file
├── docker-compose.yml            ✓
├── DEPLOYMENT_GUIDE.md           ✓
├── EXECUTIVE_SUMMARY.md          ✓
├── HACKATHON_DEMO_SCRIPT.md      ✓
└── README.md                     ✓
```

### Verify File Counts

```bash
# Count Java files
# Windows PowerShell
(Get-ChildItem -Recurse -Filter "*.java").Count
# Expected: 13+ files

# Linux/Mac
find . -name "*.java" | wc -l
# Expected: 13+ files
```

---

## Test Modern Service Locally

### Prerequisites Check

```bash
# Check Java version (need 17+)
java -version
# Expected: openjdk version "17.x.x" or higher

# Check Maven version (need 3.9+)
mvn -version
# Expected: Apache Maven 3.9.x or higher
```

### Step 1: Build the Project

```bash
cd modern-quarkus-service

# Clean and build
mvn clean package

# Expected output:
# [INFO] BUILD SUCCESS
# [INFO] Total time: ~30 seconds
```

**✅ Success indicators:**
- No compilation errors
- `BUILD SUCCESS` message
- `target/` directory created
- `target/quarkus-app/` exists

### Step 2: Run Unit Tests

```bash
mvn test

# Expected output:
# Tests run: 30+, Failures: 0, Errors: 0, Skipped: 0
# [INFO] BUILD SUCCESS
```

**✅ Success indicators:**
- All tests pass (green)
- 0 failures, 0 errors
- Test execution time < 10 seconds

### Step 3: Run in Dev Mode

```bash
mvn quarkus:dev

# Expected output:
# Listening for transport dt_socket at address: 5005
# __  ____  __  _____   ___  __ ____  ______ 
#  --/ __ \/ / / / _ | / _ \/ //_/ / / / __/ 
#  -/ /_/ / /_/ / __ |/ , _/ ,< / /_/ /\ \   
# --\___\_\____/_/ |_/_/|_/_/|_|\____/___/   
# INFO  [io.quarkus] (Quarkus Main Thread) modern-quarkus-service 1.0.0 on JVM started in 1.234s
# INFO  [io.quarkus] (Quarkus Main Thread) Profile dev activated. Live Coding activated.
```

**✅ Success indicators:**
- Application starts in < 3 seconds
- No error messages
- "Profile dev activated" message
- Port 8080 is listening

### Step 4: Test API Endpoints

**Open a new terminal** and run these tests:

#### Test 1: Health Check

```bash
# Windows PowerShell
Invoke-WebRequest -Uri http://localhost:8080/q/health | Select-Object StatusCode, Content

# Linux/Mac/Git Bash
curl http://localhost:8080/q/health

# Expected output:
# {
#   "status": "UP",
#   "checks": [...]
# }
```

**✅ Success:** Status code 200, status: "UP"

#### Test 2: OpenAPI/Swagger UI

```bash
# Open in browser
start http://localhost:8080/q/swagger-ui

# Or check endpoint
curl http://localhost:8080/q/openapi

# Expected: OpenAPI JSON specification
```

**✅ Success:** Swagger UI loads, shows `/api/credit/approve` endpoint

#### Test 3: Credit Approval (Approved Case)

```bash
# Windows PowerShell
$body = @{
    applicantName = "John Doe"
    creditScore = 720
    annualIncome = 75000
    loanAmount = 250000
    loanPurpose = "HOME_PURCHASE"
    employmentYears = 5
    existingDebt = 15000
} | ConvertTo-Json

Invoke-WebRequest -Uri http://localhost:8080/api/credit/approve `
  -Method POST `
  -ContentType "application/json" `
  -Body $body

# Linux/Mac/Git Bash
curl -X POST http://localhost:8080/api/credit/approve \
  -H "Content-Type: application/json" \
  -d '{
    "applicantName": "John Doe",
    "creditScore": 720,
    "annualIncome": 75000,
    "loanAmount": 250000,
    "loanPurpose": "HOME_PURCHASE",
    "employmentYears": 5,
    "existingDebt": 15000
  }'

# Expected output:
# {
#   "approved": true,
#   "applicantName": "John Doe",
#   "approvedAmount": 250000,
#   "interestRate": 4.25,
#   "riskScore": 78.5,
#   "reason": "Application approved based on strong credit profile"
# }
```

**✅ Success indicators:**
- Status code: 200
- `"approved": true`
- Interest rate: ~4.25%
- Risk score: 70-85

#### Test 4: Credit Approval (Rejected Case)

```bash
# Linux/Mac/Git Bash
curl -X POST http://localhost:8080/api/credit/approve \
  -H "Content-Type: application/json" \
  -d '{
    "applicantName": "Jane Smith",
    "creditScore": 620,
    "annualIncome": 35000,
    "loanAmount": 300000,
    "loanPurpose": "HOME_PURCHASE",
    "employmentYears": 1,
    "existingDebt": 25000
  }'

# Expected output:
# {
#   "approved": false,
#   "applicantName": "Jane Smith",
#   "approvedAmount": 0,
#   "interestRate": 0.0,
#   "riskScore": 42.3,
#   "reason": "Credit score below minimum threshold of 680"
# }
```

**✅ Success indicators:**
- Status code: 200
- `"approved": false`
- Reason explains rejection

#### Test 5: Boundary Case (Credit Score = 680)

```bash
curl -X POST http://localhost:8080/api/credit/approve \
  -H "Content-Type: application/json" \
  -d '{
    "applicantName": "Test User",
    "creditScore": 680,
    "annualIncome": 50000,
    "loanAmount": 200000,
    "loanPurpose": "HOME_PURCHASE",
    "employmentYears": 3,
    "existingDebt": 10000
  }'

# Expected: Should be APPROVED (680 is the minimum)
```

**✅ Success:** `"approved": true` (verifies 680 threshold change)

### Step 5: Check Metrics

```bash
curl http://localhost:8080/q/metrics

# Expected: Prometheus-format metrics
# HELP http_server_requests_seconds
# TYPE http_server_requests_seconds summary
# http_server_requests_seconds_count{...} 5
# ...
```

**✅ Success:** Metrics endpoint returns data

### Step 6: Stop Dev Mode

Press `Ctrl+C` in the terminal running `mvn quarkus:dev`

---

## Test with Docker

### Prerequisites Check

```bash
# Check Docker version
docker --version
# Expected: Docker version 24.0.0 or higher

# Check Docker Compose version
docker-compose --version
# Expected: Docker Compose version 2.x.x or higher

# Check Docker is running
docker ps
# Expected: No errors (may show empty list)
```

### Step 1: Build Docker Image

```bash
cd modern-quarkus-service

docker build -t modern-credit-service:1.0.0 .

# Expected output:
# [+] Building 45.2s (12/12) FINISHED
# => => naming to docker.io/library/modern-credit-service:1.0.0
```

**✅ Success indicators:**
- Build completes without errors
- Image size: ~200-300 MB
- Build time: 30-60 seconds

### Step 2: Verify Image

```bash
docker images | grep modern-credit-service

# Expected output:
# modern-credit-service   1.0.0   abc123def456   2 minutes ago   250MB
```

### Step 3: Run Single Container

```bash
docker run -d \
  --name modern-credit-test \
  -p 8080:8080 \
  modern-credit-service:1.0.0

# Wait 5 seconds for startup
Start-Sleep -Seconds 5  # PowerShell
# sleep 5  # Linux/Mac

# Check container is running
docker ps | grep modern-credit-test

# Expected: Container status "Up X seconds"
```

**✅ Success indicators:**
- Container starts successfully
- Status: "Up" (not "Restarting")
- Port 8080 is mapped

### Step 4: Test Container

```bash
# Health check
curl http://localhost:8080/q/health

# API test
curl -X POST http://localhost:8080/api/credit/approve \
  -H "Content-Type: application/json" \
  -d '{"applicantName":"Test","creditScore":720,"annualIncome":75000,"loanAmount":250000,"loanPurpose":"HOME_PURCHASE","employmentYears":5,"existingDebt":15000}'

# Expected: Same responses as local testing
```

### Step 5: Check Container Logs

```bash
docker logs modern-credit-test

# Expected output:
# INFO  [io.quarkus] (main) modern-quarkus-service 1.0.0 on JVM started in 0.8s
# INFO  [io.quarkus] (main) Profile prod activated.
# INFO  [io.quarkus] (main) Installed features: [...]
```

**✅ Success indicators:**
- No error messages
- Startup time < 2 seconds
- "Profile prod activated"

### Step 6: Stop and Remove Container

```bash
docker stop modern-credit-test
docker rm modern-credit-test
```

### Step 7: Test Full Stack with Docker Compose

```bash
cd ..  # Back to project root

# Start all services
docker-compose up -d

# Expected output:
# Creating network "business-logic-time-machine_credit-network" ... done
# Creating modern-credit-service ... done
# Creating prometheus ... done
# Creating grafana ... done
```

**✅ Success indicators:**
- All 3 containers start
- No error messages
- Network created

### Step 8: Verify All Services

```bash
# Check all containers are running
docker-compose ps

# Expected output:
# NAME                    STATUS
# modern-credit-service   Up X seconds (healthy)
# prometheus              Up X seconds
# grafana                 Up X seconds
```

**✅ Success:** All services show "Up" status

### Step 9: Test Each Service

```bash
# Test Modern Service
curl http://localhost:8080/q/health
# Expected: {"status":"UP"}

# Test Prometheus
curl http://localhost:9090/-/healthy
# Expected: Prometheus is Healthy.

# Test Grafana (in browser)
start http://localhost:3000
# Expected: Grafana login page (admin/admin)
```

### Step 10: View Logs

```bash
# All services
docker-compose logs

# Specific service
docker-compose logs modern-credit-service

# Follow logs
docker-compose logs -f
```

### Step 11: Stop All Services

```bash
docker-compose down

# With volume cleanup
docker-compose down -v
```

---

## Verify All Features

### 1. Check Analysis Files

```bash
# Verify business rules extraction
cat analysis/step1-business-rules-extraction.json | grep -c "rule_"
# Expected: 17 (number of rules)

# Check plain English documentation
wc -l analysis/step2-business-rules-plain-english.md
# Expected: 434 lines

# Check flowchart visualization
grep -c "```mermaid" analysis/step3-flowchart-visualization.md
# Expected: 6 (number of diagrams)

# Check performance benchmarks
wc -l analysis/performance-benchmarks.md
# Expected: 389 lines
```

### 2. Check Infrastructure Files

```bash
# Verify Dockerfile exists and is valid
docker build -t test-build modern-quarkus-service/ --no-cache
# Expected: Successful build

# Verify docker-compose.yml syntax
docker-compose config
# Expected: No errors, shows parsed configuration

# Verify Kubernetes manifests
kubectl apply --dry-run=client -f k8s/deployment.yml
# Expected: No errors (even without cluster)
```

### 3. Check CI/CD Pipeline

```bash
# Verify GitHub Actions workflow syntax
cat .github/workflows/ci-cd.yml | grep "jobs:"
# Expected: Shows job definitions

# Count number of jobs
grep -c "^  [a-z-]*:$" .github/workflows/ci-cd.yml
# Expected: 6 jobs
```

### 4. Check Documentation

```bash
# Verify all documentation files exist
ls -la *.md

# Expected files:
# README.md
# DEPLOYMENT_GUIDE.md
# EXECUTIVE_SUMMARY.md
# HACKATHON_DEMO_SCRIPT.md

# Check documentation completeness
wc -l *.md
# Expected total: 2,000+ lines
```

---

## Run Complete Test Suite

### 1. Unit Tests

```bash
cd modern-quarkus-service

mvn test

# Expected output:
# [INFO] Tests run: 30+, Failures: 0, Errors: 0, Skipped: 0
# [INFO] BUILD SUCCESS
```

**Check specific test classes:**

```bash
# CreditApprovalServiceTest
mvn test -Dtest=CreditApprovalServiceTest
# Expected: 15+ tests pass

# RiskScoringServiceTest
mvn test -Dtest=RiskScoringServiceTest
# Expected: 10+ tests pass

# CreditApprovalResourceTest
mvn test -Dtest=CreditApprovalResourceTest
# Expected: 8+ tests pass
```

### 2. Integration Tests

```bash
mvn verify

# Expected output:
# [INFO] Tests run: 30+, Failures: 0, Errors: 0, Skipped: 0
# [INFO] BUILD SUCCESS
```

### 3. Test Coverage Report

```bash
mvn clean verify jacoco:report

# Check coverage report
start target/site/jacoco/index.html  # Windows
# open target/site/jacoco/index.html  # Mac
# xdg-open target/site/jacoco/index.html  # Linux

# Expected coverage:
# Line Coverage: 95%+
# Branch Coverage: 85%+
```

### 4. Verify Test Results

```bash
# Check test reports
ls target/surefire-reports/

# Expected files:
# TEST-*.xml (JUnit XML reports)
# *.txt (text summaries)
```

---

## Check Documentation

### 1. README Completeness

```bash
# Check README sections
grep "^##" README.md

# Expected sections:
# ## Overview
# ## Key Features
# ## Quick Start
# ## Project Structure
# ## Demo Metrics
# ## Technology Stack
```

### 2. Demo Script Completeness

```bash
# Check demo script timing
grep "minutes" HACKATHON_DEMO_SCRIPT.md | wc -l
# Expected: Multiple time markers

# Verify Q&A section exists
grep -A 10 "Q&A Preparation" HACKATHON_DEMO_SCRIPT.md
```

### 3. Deployment Guide Completeness

```bash
# Check deployment guide sections
grep "^###" DEPLOYMENT_GUIDE.md | wc -l
# Expected: 50+ subsections

# Verify all deployment types covered
grep -E "(Docker|Kubernetes|AWS|GCP|Azure)" DEPLOYMENT_GUIDE.md | wc -l
# Expected: 20+ mentions
```

### 4. Executive Summary Completeness

```bash
# Check metrics in executive summary
grep -E "(\$|%|x)" EXECUTIVE_SUMMARY.md | wc -l
# Expected: 30+ quantified metrics
```

---

## Troubleshooting

### Issue: Maven Build Fails

**Symptoms:**
- Compilation errors
- Dependency resolution failures

**Solutions:**

```bash
# Clear Maven cache
mvn clean
rm -rf ~/.m2/repository/com/modern

# Update dependencies
mvn dependency:purge-local-repository
mvn clean install

# Use Maven wrapper (if available)
./mvnw clean package
```

### Issue: Docker Build Fails

**Symptoms:**
- "Cannot connect to Docker daemon"
- Build hangs or times out

**Solutions:**

```bash
# Check Docker is running
docker info

# Restart Docker Desktop (Windows/Mac)
# Or restart Docker service (Linux)
sudo systemctl restart docker

# Clean Docker cache
docker system prune -a

# Rebuild with no cache
docker build --no-cache -t modern-credit-service:1.0.0 .
```

### Issue: Port 8080 Already in Use

**Symptoms:**
- "Address already in use"
- Application won't start

**Solutions:**

```bash
# Windows - Find process using port 8080
netstat -ano | findstr :8080
# Kill process: taskkill /PID <PID> /F

# Linux/Mac - Find and kill process
lsof -ti:8080 | xargs kill -9

# Or use different port
mvn quarkus:dev -Dquarkus.http.port=8081
```

### Issue: Tests Fail

**Symptoms:**
- Test failures
- Assertion errors

**Solutions:**

```bash
# Run tests with verbose output
mvn test -X

# Run specific failing test
mvn test -Dtest=ClassName#methodName

# Skip tests temporarily
mvn package -DskipTests

# Check test logs
cat target/surefire-reports/*.txt
```

### Issue: Docker Compose Services Won't Start

**Symptoms:**
- Containers exit immediately
- Health checks fail

**Solutions:**

```bash
# Check logs
docker-compose logs

# Restart services
docker-compose restart

# Rebuild and restart
docker-compose down
docker-compose build --no-cache
docker-compose up -d

# Check resource usage
docker stats
```

---

## Final Verification Checklist

Use this checklist to ensure everything is working:

### Core Functionality
- [ ] Project builds successfully (`mvn clean package`)
- [ ] All tests pass (`mvn test`)
- [ ] Application starts locally (`mvn quarkus:dev`)
- [ ] Health endpoint responds (`/q/health`)
- [ ] API endpoint works (`/api/credit/approve`)
- [ ] Swagger UI loads (`/q/swagger-ui`)
- [ ] Metrics endpoint works (`/q/metrics`)

### Docker
- [ ] Docker image builds (`docker build`)
- [ ] Container runs successfully (`docker run`)
- [ ] Container health check passes
- [ ] Docker Compose starts all services
- [ ] All services are healthy

### Documentation
- [ ] README.md is complete
- [ ] DEPLOYMENT_GUIDE.md is comprehensive
- [ ] EXECUTIVE_SUMMARY.md has metrics
- [ ] HACKATHON_DEMO_SCRIPT.md is ready
- [ ] All analysis files are present

### Infrastructure
- [ ] Dockerfile is valid
- [ ] docker-compose.yml works
- [ ] Kubernetes manifests are valid
- [ ] CI/CD pipeline is configured
- [ ] Monitoring setup is complete

### Testing
- [ ] Unit tests: 30+ tests pass
- [ ] Integration tests pass
- [ ] Test coverage > 95%
- [ ] Boundary cases tested (680 threshold)

---

## Quick Verification Script

Save this as `verify.sh` (Linux/Mac) or `verify.ps1` (Windows):

```bash
#!/bin/bash
# Quick verification script

echo "=== Business Logic Time Machine - Verification ==="
echo ""

echo "1. Checking project structure..."
test -f README.md && echo "✓ README.md exists" || echo "✗ README.md missing"
test -f docker-compose.yml && echo "✓ docker-compose.yml exists" || echo "✗ docker-compose.yml missing"
test -f modern-quarkus-service/pom.xml && echo "✓ pom.xml exists" || echo "✗ pom.xml missing"

echo ""
echo "2. Checking Java and Maven..."
java -version 2>&1 | grep "version" && echo "✓ Java installed" || echo "✗ Java not found"
mvn -version 2>&1 | grep "Apache Maven" && echo "✓ Maven installed" || echo "✗ Maven not found"

echo ""
echo "3. Building project..."
cd modern-quarkus-service
mvn clean package -DskipTests > /dev/null 2>&1 && echo "✓ Build successful" || echo "✗ Build failed"

echo ""
echo "4. Running tests..."
mvn test > /dev/null 2>&1 && echo "✓ Tests passed" || echo "✗ Tests failed"

echo ""
echo "=== Verification Complete ==="
```

Run with: `bash verify.sh` or `./verify.ps1`

---

**Need Help?**
- Check the [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) for detailed instructions
- Review logs: `docker-compose logs` or `mvn test -X`
- Open an issue on GitHub

**Everything Working?** 🎉
You're ready for the hackathon demo! Review [HACKATHON_DEMO_SCRIPT.md](HACKATHON_DEMO_SCRIPT.md) for presentation guidance.