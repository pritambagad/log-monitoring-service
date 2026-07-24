# Log Monitoring Microservice

A fault-tolerant microservice for log aggregation, real-time analysis, and archiving, built with Spring Boot, Spring Data JPA, and the AWS S3 SDK.

## 🏗️ Architecture

1. **Ingestion API:** Exposes a fast REST endpoint (`POST /api/logs`) for other microservices to send log payloads asynchronously.
2. **Real-time Querying:** Exposes search endpoints (`GET /api/logs/search`) to quickly filter logs by `serviceName` or `level` using Spring Data JPA and a relational database (H2 in-memory for local dev).
3. **AWS S3 Archiver:** To prevent the relational database from growing indefinitely, a background `@Scheduled` job wakes up every 60 seconds, fetches unarchived logs, writes them to a batch file, and pushes them to cheap, long-term cold storage in AWS S3 using the AWS Java SDK v2.

## 🚀 How to Run Locally

This project is completely containerized. You do not need Java or Maven installed on your host machine.

```bash
# Build the Docker image (uses a multi-stage Maven build)
docker build -t log-monitoring:latest .

# Run the container on port 8080
docker run --rm -p 8080:8080 log-monitoring:latest
```

## 🧪 Testing the API

Once the Docker container is running, you can test the endpoints:

**1. Ingest a new log:**
```bash
curl -X POST http://localhost:8080/api/logs \
     -H "Content-Type: application/json" \
     -d '{"serviceName": "payment-service", "level": "ERROR", "message": "Failed to charge credit card due to timeout."}'
```

**2. Query logs by service:**
```bash
curl "http://localhost:8080/api/logs/search?serviceName=payment-service"
```

**3. Watch the Archiver:**
Check the Docker container logs after 60 seconds. You will see the `S3ArchiveService` automatically fetch the unarchived logs and simulate an upload to AWS S3.

## ⚙️ CI/CD

This repository includes a GitHub Actions workflow (`.github/workflows/ci.yml`). On every push to `main`, the pipeline automatically checks out the code, provisions JDK 17, compiles the `.jar` using Maven, and verifies that the Docker image builds successfully.
