# USSD Query API

A Spring Boot REST API for querying USSD Call Detail Records with custom error handling, Swagger documentation, and health monitoring.

## Prerequisites

- Java 25+
- Maven 3.9+
- PostgreSQL 17+ (database)

## Setup & Run

### 1. Clone & Install

```bash
cd /Users/trendy/IdeaProjects/ussd-query-api
./mvnw clean install
```

### 2. Configure Database

Set environment variables or edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ussd
    username: postgres
    password: password
```

Or pass via command-line:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/ussd
export DB_USERNAME=postgres
export DB_PASSWORD=password
```

### 3. Run the Application

```bash
./mvnw spring-boot:run
```

Server starts on `http://localhost:8080` (configurable via `SERVER_PORT` env var).

## API Documentation & Tools

### Swagger UI

Visit: **http://localhost:8080/swagger-ui.html**

Browse and test all endpoints interactively.

### OpenAPI JSON

**http://localhost:8080/v3/api-docs**

Raw OpenAPI 3.1 specification.

### Actuator Health

**http://localhost:8080/actuator/health**

Exposed endpoints: `health`, `info`, `metrics`

## Sample Request

### Query Call Records

```bash
curl -X POST http://localhost:8080/api/ussd/query \
  -H "Content-Type: application/json" \
  -d '{
    "record_date_start": "2026-01-01 00:00:00",
    "record_date_end": "2026-01-31 23:59:59",
    "msisdn": "1234567890",
    "imsi": "310410123456789"
  }'
```

#### Response (200 OK)

```json
[
  {
    "recordDate": "2026-01-15T14:30:45",
    "msisdn": "1234567890",
    "imsi": "310410123456789"
  }
]
```

#### Bad Request (400) — Invalid Date Format

```bash
curl -X POST http://localhost:8080/api/ussd/query \
  -H "Content-Type: application/json" \
  -d '{
    "record_date_start": "2026-01-01",
    "record_date_end": "2026-01-31"
  }'
```

Response:

```json
{
  "timestamp": "2026-03-27T12:00:00+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid value for 'record_date_start'. Expected format: yyyy-MM-dd HH:mm:ss.",
  "path": "/api/ussd/query",
  "fieldErrors": []
}
```

#### Bad Request (400) — Missing Required Fields

```bash
curl -X POST http://localhost:8080/api/ussd/query \
  -H "Content-Type: application/json" \
  -d '{}'
```

Response:

```json
{
  "timestamp": "2026-03-27T12:00:00+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/ussd/query",
  "fieldErrors": [
    {
      "field": "recordDateStart",
      "message": "record_date_start is required"
    },
    {
      "field": "recordDateEnd",
      "message": "record_date_end is required"
    }
  ]
}
```

#### Bad Request (400) — Start After End

```bash
curl -X POST http://localhost:8080/api/ussd/query \
  -H "Content-Type: application/json" \
  -d '{
    "record_date_start": "2026-01-31 23:59:59",
    "record_date_end": "2026-01-01 00:00:00"
  }'
```

Response:

```json
{
  "timestamp": "2026-03-27T12:00:00+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "record_date_start must be less than or equal to record_date_end",
  "path": "/api/ussd/query",
  "fieldErrors": []
}
```
