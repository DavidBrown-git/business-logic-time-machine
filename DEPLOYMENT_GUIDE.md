# Deployment Guide: Business Logic Time Machine

## Quick Start Guide

This guide provides step-by-step instructions for deploying the Modern Credit Approval Service in various environments.

---

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Local Development](#local-development)
3. [Docker Deployment](#docker-deployment)
4. [Kubernetes Deployment](#kubernetes-deployment)
5. [Cloud Deployment](#cloud-deployment)
6. [Configuration Management](#configuration-management)
7. [Monitoring Setup](#monitoring-setup)
8. [Troubleshooting](#troubleshooting)

---

## Prerequisites

### Required Software

- **Java 17+** (OpenJDK or Oracle JDK)
- **Maven 3.9+**
- **Docker 24.0+** (for containerized deployment)
- **kubectl 1.28+** (for Kubernetes deployment)
- **Git** (for version control)

### Optional Tools

- **Docker Compose** (for local multi-container setup)
- **Helm 3.0+** (for Kubernetes package management)
- **Postman/curl** (for API testing)

---

## Local Development

### 1. Clone the Repository

```bash
git clone https://github.com/your-org/business-logic-time-machine.git
cd business-logic-time-machine/modern-quarkus-service
```

### 2. Build the Application

```bash
mvn clean package
```

### 3. Run in Development Mode

```bash
mvn quarkus:dev
```

The application will start on `http://localhost:8080` with:
- **Hot reload** enabled
- **Dev UI** available at `http://localhost:8080/q/dev`
- **OpenAPI UI** at `http://localhost:8080/q/swagger-ui`

### 4. Run Tests

```bash
# Unit tests only
mvn test

# All tests including integration
mvn verify

# With coverage report
mvn clean verify jacoco:report
```

### 5. Test the API

```bash
# Health check
curl http://localhost:8080/q/health

# Credit approval request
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
```

---

## Docker Deployment

### 1. Build Docker Image

```bash
cd modern-quarkus-service
docker build -t modern-credit-service:1.0.0 .
```

### 2. Run Single Container

```bash
docker run -d \
  --name modern-credit-service \
  -p 8080:8080 \
  -e CREDIT_RULES_MIN_CREDIT_SCORE=680 \
  modern-credit-service:1.0.0
```

### 3. Run with Docker Compose (Recommended)

```bash
cd ..  # Back to project root
docker-compose up -d
```

This starts:
- **Modern Credit Service** on port 8080
- **Prometheus** on port 9090
- **Grafana** on port 3000

### 4. Access Services

- **API:** http://localhost:8080/api/credit/approve
- **Health:** http://localhost:8080/q/health
- **Metrics:** http://localhost:8080/q/metrics
- **Prometheus:** http://localhost:9090
- **Grafana:** http://localhost:3000 (admin/admin)

### 5. View Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f modern-credit-service
```

### 6. Stop Services

```bash
docker-compose down

# Remove volumes too
docker-compose down -v
```

---

## Kubernetes Deployment

### 1. Prerequisites

Ensure you have:
- A running Kubernetes cluster (minikube, kind, or cloud provider)
- `kubectl` configured to access your cluster
- Appropriate permissions to create resources

### 2. Create Namespace

```bash
kubectl create namespace production
```

### 3. Deploy Application

```bash
kubectl apply -f k8s/deployment.yml
```

This creates:
- **Deployment** with 3 replicas
- **Service** (ClusterIP)
- **ConfigMap** for business rules
- **HorizontalPodAutoscaler** (3-10 pods)
- **Ingress** for external access

### 4. Verify Deployment

```bash
# Check pods
kubectl get pods -n production

# Check service
kubectl get svc -n production

# Check HPA
kubectl get hpa -n production

# View logs
kubectl logs -f deployment/modern-credit-service -n production
```

### 5. Access the Application

#### Port Forward (for testing)

```bash
kubectl port-forward svc/modern-credit-service 8080:80 -n production
```

Then access: http://localhost:8080/api/credit/approve

#### Via Ingress (production)

Configure DNS to point `api.example.com` to your ingress controller, then access:
https://api.example.com/api/credit/approve

### 6. Update Business Rules

```bash
# Edit ConfigMap
kubectl edit configmap credit-rules-config -n production

# Or apply changes
kubectl apply -f - <<EOF
apiVersion: v1
kind: ConfigMap
metadata:
  name: credit-rules-config
  namespace: production
data:
  min-credit-score: "650"  # Changed from 680
  min-income: "30000"
  max-dti-ratio: "43.0"
EOF

# Restart pods to pick up changes
kubectl rollout restart deployment/modern-credit-service -n production
```

### 7. Scale Application

```bash
# Manual scaling
kubectl scale deployment modern-credit-service --replicas=5 -n production

# HPA will auto-scale based on CPU/memory
kubectl get hpa -n production -w
```

### 8. Rolling Update

```bash
# Update image
kubectl set image deployment/modern-credit-service \
  modern-credit-service=your-registry/modern-credit-service:1.1.0 \
  -n production

# Monitor rollout
kubectl rollout status deployment/modern-credit-service -n production

# Rollback if needed
kubectl rollout undo deployment/modern-credit-service -n production
```

---

## Cloud Deployment

### AWS ECS (Elastic Container Service)

```bash
# 1. Push image to ECR
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com

docker tag modern-credit-service:1.0.0 \
  <account-id>.dkr.ecr.us-east-1.amazonaws.com/modern-credit-service:1.0.0

docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/modern-credit-service:1.0.0

# 2. Create ECS task definition and service via AWS Console or CLI
```

### Google Cloud Run

```bash
# 1. Build and push to GCR
gcloud builds submit --tag gcr.io/<project-id>/modern-credit-service:1.0.0

# 2. Deploy to Cloud Run
gcloud run deploy modern-credit-service \
  --image gcr.io/<project-id>/modern-credit-service:1.0.0 \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars CREDIT_RULES_MIN_CREDIT_SCORE=680
```

### Azure Container Instances

```bash
# 1. Push to ACR
az acr login --name <registry-name>
docker tag modern-credit-service:1.0.0 \
  <registry-name>.azurecr.io/modern-credit-service:1.0.0
docker push <registry-name>.azurecr.io/modern-credit-service:1.0.0

# 2. Deploy to ACI
az container create \
  --resource-group myResourceGroup \
  --name modern-credit-service \
  --image <registry-name>.azurecr.io/modern-credit-service:1.0.0 \
  --cpu 1 --memory 1 \
  --registry-login-server <registry-name>.azurecr.io \
  --registry-username <username> \
  --registry-password <password> \
  --dns-name-label modern-credit-service \
  --ports 8080
```

---

## Configuration Management

### Environment Variables

The application supports configuration via environment variables:

```bash
# Business Rules
CREDIT_RULES_MIN_CREDIT_SCORE=680
CREDIT_RULES_MIN_INCOME=30000
CREDIT_RULES_MAX_DTI_RATIO=43.0
CREDIT_RULES_MAX_LTV_RATIO=80.0
CREDIT_RULES_MIN_EMPLOYMENT_YEARS=2

# Risk Scoring Weights
RISK_SCORING_CREDIT_SCORE_WEIGHT=0.35
RISK_SCORING_INCOME_WEIGHT=0.25
RISK_SCORING_DTI_WEIGHT=0.20
RISK_SCORING_LTV_WEIGHT=0.15
RISK_SCORING_EMPLOYMENT_WEIGHT=0.05

# Interest Rate Tiers
INTEREST_RATE_EXCELLENT_RATE=3.5
INTEREST_RATE_GOOD_RATE=4.25
INTEREST_RATE_FAIR_RATE=5.5
INTEREST_RATE_POOR_RATE=7.0

# Application Settings
QUARKUS_HTTP_PORT=8080
QUARKUS_HTTP_HOST=0.0.0.0
```

### Configuration Files

#### application.yml (default)

Located at `src/main/resources/application.yml`

#### application-prod.yml (production)

Create for production-specific settings:

```yaml
quarkus:
  log:
    level: INFO
  http:
    access-log:
      enabled: true
```

Run with: `java -Dquarkus.profile=prod -jar quarkus-run.jar`

### Secrets Management

#### Kubernetes Secrets

```bash
# Create secret
kubectl create secret generic credit-service-secrets \
  --from-literal=database-password=<password> \
  --from-literal=api-key=<api-key> \
  -n production

# Reference in deployment
env:
- name: DATABASE_PASSWORD
  valueFrom:
    secretKeyRef:
      name: credit-service-secrets
      key: database-password
```

#### Docker Secrets

```bash
# Create secret
echo "my-secret-value" | docker secret create db_password -

# Use in docker-compose.yml
secrets:
  db_password:
    external: true
```

---

## Monitoring Setup

### Prometheus Metrics

The application exposes metrics at `/q/metrics`:

```bash
curl http://localhost:8080/q/metrics
```

Key metrics:
- `http_server_requests_seconds` - Request duration
- `jvm_memory_used_bytes` - Memory usage
- `application_credit_approvals_total` - Total approvals
- `application_credit_rejections_total` - Total rejections

### Grafana Dashboards

1. Access Grafana: http://localhost:3000
2. Login: admin/admin
3. Add Prometheus datasource: http://prometheus:9090
4. Import dashboard ID: 4701 (JVM Micrometer)

### Health Checks

```bash
# Liveness (is the app running?)
curl http://localhost:8080/q/health/live

# Readiness (can it handle traffic?)
curl http://localhost:8080/q/health/ready

# Startup (has it finished starting?)
curl http://localhost:8080/q/health/started
```

### Logging

#### View Logs

```bash
# Docker
docker logs -f modern-credit-service

# Kubernetes
kubectl logs -f deployment/modern-credit-service -n production

# Follow logs from all pods
kubectl logs -f -l app=modern-credit-service -n production
```

#### Log Levels

Set via environment variable:

```bash
QUARKUS_LOG_LEVEL=DEBUG  # DEBUG, INFO, WARN, ERROR
```

---

## Troubleshooting

### Common Issues

#### 1. Application Won't Start

**Symptom:** Container exits immediately

**Solution:**
```bash
# Check logs
docker logs modern-credit-service

# Common causes:
# - Port 8080 already in use
# - Invalid configuration
# - Missing dependencies
```

#### 2. High Memory Usage

**Symptom:** Container OOM killed

**Solution:**
```bash
# Increase memory limit
docker run -m 512m modern-credit-service:1.0.0

# Or in Kubernetes
resources:
  limits:
    memory: "512Mi"
```

#### 3. Slow Response Times

**Symptom:** Requests taking > 1 second

**Solution:**
```bash
# Check metrics
curl http://localhost:8080/q/metrics | grep http_server_requests

# Scale up
kubectl scale deployment modern-credit-service --replicas=5 -n production

# Check resource limits
kubectl describe pod <pod-name> -n production
```

#### 4. Configuration Not Applied

**Symptom:** Business rules not updating

**Solution:**
```bash
# Verify ConfigMap
kubectl get configmap credit-rules-config -n production -o yaml

# Restart pods
kubectl rollout restart deployment/modern-credit-service -n production

# Check environment variables
kubectl exec -it <pod-name> -n production -- env | grep CREDIT
```

#### 5. Health Check Failures

**Symptom:** Pods in CrashLoopBackOff

**Solution:**
```bash
# Check health endpoints
kubectl exec -it <pod-name> -n production -- curl localhost:8080/q/health

# Increase probe timeouts
livenessProbe:
  initialDelaySeconds: 30  # Increase from 10
  timeoutSeconds: 10       # Increase from 3
```

### Debug Mode

Enable debug logging:

```bash
# Docker
docker run -e QUARKUS_LOG_LEVEL=DEBUG modern-credit-service:1.0.0

# Kubernetes
kubectl set env deployment/modern-credit-service \
  QUARKUS_LOG_LEVEL=DEBUG -n production
```

### Performance Profiling

```bash
# Enable JFR (Java Flight Recorder)
java -XX:StartFlightRecording=duration=60s,filename=recording.jfr \
  -jar quarkus-run.jar

# Analyze with JDK Mission Control
jmc recording.jfr
```

---

## Security Best Practices

### 1. Use Non-Root User

Already configured in Dockerfile:
```dockerfile
USER 185
```

### 2. Scan for Vulnerabilities

```bash
# Trivy scan
trivy image modern-credit-service:1.0.0

# Snyk scan
snyk container test modern-credit-service:1.0.0
```

### 3. Enable TLS

```yaml
quarkus:
  http:
    ssl:
      certificate:
        file: /path/to/cert.pem
        key-file: /path/to/key.pem
```

### 4. Network Policies

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: modern-credit-service-netpol
spec:
  podSelector:
    matchLabels:
      app: modern-credit-service
  ingress:
  - from:
    - podSelector:
        matchLabels:
          role: frontend
    ports:
    - protocol: TCP
      port: 8080
```

---

## Backup and Recovery

### Configuration Backup

```bash
# Backup Kubernetes resources
kubectl get all,configmap,secret -n production -o yaml > backup.yaml

# Restore
kubectl apply -f backup.yaml
```

### Database Backup (if applicable)

```bash
# PostgreSQL example
kubectl exec -it <postgres-pod> -n production -- \
  pg_dump -U postgres creditdb > backup.sql

# Restore
kubectl exec -i <postgres-pod> -n production -- \
  psql -U postgres creditdb < backup.sql
```

---

## Performance Tuning

### JVM Options

```bash
# Optimize for container
-XX:+UseContainerSupport
-XX:MaxRAMPercentage=75.0
-XX:+UseG1GC
-XX:MaxGCPauseMillis=100
```

### Quarkus Optimizations

```yaml
quarkus:
  thread-pool:
    core-threads: 4
    max-threads: 20
  vertx:
    event-loops-pool-size: 4
```

---

## Support

For issues or questions:
- **GitHub Issues:** https://github.com/your-org/business-logic-time-machine/issues
- **Documentation:** https://docs.example.com
- **Slack:** #credit-service-support

---

**Last Updated:** 2026-04-30  
**Version:** 1.0.0  
**Maintainer:** DevOps Team