# Patient Management Service

A multi-module Spring Boot project demonstrating REST API development, PostgreSQL persistence, Docker packaging, and microservice communication with gRPC.

The repository contains two independent services:

| Module | Port | Responsibility |
|---|---:|---|
| `patient-service` | `4000` REST | Manages patient records through CRUD APIs and a PostgreSQL database |
| `billing-service` | `4001` REST; `8080` gRPC | Provides a demonstration `CreateBillingAccount` gRPC RPC |

```text
HTTP client
    |
    | REST /api/v1/patients
    v
patient-service :4000
    |
    | gRPC CreateBillingAccount
    v
billing-service :8080
```

## Technology Stack

- Java 25
- Spring Boot 4.2
- Spring Web MVC
- Spring Data JPA
- Bean Validation
- PostgreSQL
- H2 support
- Protocol Buffers 3
- gRPC 1.84.1
- Spring gRPC starter 3.1.0
- Maven
- Docker
- SpringDoc OpenAPI

## Project Structure

```text
Patient-Management-Service/
|-- patient-service/
|   |-- src/main/java/com/pms/patientservice/
|   |   |-- controller/       # REST endpoints
|   |   |-- service/          # Business logic
|   |   |-- repository/       # Spring Data JPA repositories
|   |   |-- model/            # Patient database entity
|   |   |-- dto/              # API request and response models
|   |   |-- mapper/           # Entity/DTO conversion
|   |   |-- grpc/             # Billing gRPC client
|   |   `-- exception/        # Domain exceptions and global handlers
|   |-- src/main/proto/       # Billing contract copy used by the client
|   |-- src/main/resources/   # Configuration and seed data
|   `-- Dockerfile
|-- billing-service/
|   |-- src/main/java/com/pms/billingservice/
|   |   `-- grpc/             # Billing gRPC implementation
|   |-- src/main/proto/       # Billing Protocol Buffer contract
|   `-- Dockerfile
|-- api-requests/              # IntelliJ HTTP client examples
|-- grpc-requests/             # IntelliJ gRPC client example
|-- db-volumes/                # PostgreSQL bind-mount data location
`-- Notes/                     # Setup and database synchronization notes
```

## Phase 1: Patient REST Service

### Entity and database model

`Patient` is the JPA entity stored in the `patient` table.

| Field | Java type | Database column |
|---|---|---|
| `uhid` | `UUID` | `uhid`, primary key |
| `patientName` | `String` | `patient_name` |
| `emailId` | `String` | `email_id`, unique |
| `address` | `String` | `address` |
| `dob` | `LocalDate` | `dob` |
| `regDate` | `LocalDate` | `reg_date` |

The UUID is generated with JPA's `GenerationType.AUTO`.

### Request flow

```text
Client
  -> PatientController
  -> Validation
  -> PatientService
  -> PatientRepo
  -> PostgreSQL or configured JPA database
  -> PatientMapper
  -> PatientResponseDTO
```

The application uses:

- `PatientController` for REST endpoints;
- `PatientService` for business rules;
- `PatientRepo` for CRUD and email uniqueness queries;
- `PatientMapper` for entity/DTO conversion;
- `GlobalExceptionHandler` for HTTP 400 validation and domain errors.

### REST API

Base URL: `http://localhost:4000/api/v1/patients`

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/patients` | Retrieve all patients |
| `POST` | `/api/v1/patients` | Create a patient |
| `PUT` | `/api/v1/patients/{id}` | Update a patient |
| `DELETE` | `/api/v1/patients/{id}` | Delete a patient |

Create request:

```json
{
  "patient_name": "Krishna",
  "email": "krishna@gmail.com",
  "address": "AOT",
  "dob": "2026-11-26",
  "reg_date": "2026-12-26"
}
```

Create a patient:

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:4000/api/v1/patients" `
  -ContentType "application/json" `
  -Body '{"patient_name":"Krishna","email":"krishna@gmail.com","address":"AOT","dob":"2026-11-26","reg_date":"2026-12-26"}'
```

Retrieve patients:

```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:4000/api/v1/patients"
```

The create request requires `reg_date`. Updates use the default validation group and do not require `reg_date`.

## Phase 2: Database and Docker

### PostgreSQL container setup

The project documentation uses a PostgreSQL container named `patient-service-db`:

| Setting | Value |
|---|---|
| Container name | `patient-service-db` |
| Host port | `5000` |
| PostgreSQL port | `5432` |
| Database | `db` |
| User | `admin` |
| Password | `admin` |
| Host JDBC URL | `jdbc:postgresql://localhost:5000/db` |
| Persisted volume | `db-volumes/patient-service-db` |

Create the container manually with Docker:

```powershell
docker run --name patient-service-db `
  -e POSTGRES_DB=db `
  -e POSTGRES_USER=admin `
  -e POSTGRES_PASSWORD=admin `
  -p 5000:5432 `
  -v "${PWD}\db-volumes\patient-service-db:/var/lib/postgresql" `
  postgres:latest
```

There is no Docker Compose file in the repository.

### Enable PostgreSQL in Spring Boot

PostgreSQL configuration is commented out in `patient-service/src/main/resources/application.properties`. For PostgreSQL, add:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5000/db
spring.datasource.username=admin
spring.datasource.password=admin
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.defer-datasource-initialization=true
spring.sql.init.mode=always
```

The application also contains `data.sql`, which inserts seed patients only when the configured database initialization mode allows it. Keep `ddl-auto=update` or an existing schema so the `patient` table exists before data insertion.

When running the patient service in Docker, use `host.docker.internal:5000` as the database host, or connect both containers to an explicit Docker network.

### Database backup and restore

Export:

```powershell
docker exec patient-service-db pg_dump -U admin -d db -F c -f /tmp/db.backup
docker cp patient-service-db:/tmp/db.backup .\db.backup
```

Restore:

```powershell
docker cp .\db.backup patient-service-db:/tmp/db.backup
docker exec patient-service-db pg_restore -U admin -d db --clean --if-exists --no-owner /tmp/db.backup
```

Stop the Spring Boot application before export or restore. Database backups and `db-volumes/` are local state and should not be committed.

## Phase 3: gRPC Billing Microservice

### Protocol contract

`billing-service/src/main/proto/billing_service.proto` defines:

```proto
service BillingService {
  rpc CreateBillingAccount(BillingRequest) returns (BillingResponse);
}

message BillingRequest {
  string patient_id = 1;
  string patient_name = 2;
  string email = 3;
}

message BillingResponse {
  string account_id = 1;
  string status = 2;
}
```

`patient-service` contains a copy of the contract and generates the Java gRPC client classes during Maven compilation.

Maven builds generate classes under:

```text
target/generated-sources/protobuf/
```

### Billing server

The `BillingGrpcService` is registered with `@GrpcService`. It overrides `createBillingAccount(...)` and currently returns a demonstration response:

```json
{
  "accountId": "Acct12345",
  "status": "SUCCESS"
}
```

This implementation does not persist billing accounts or connect to a billing database.

### Example gRPC request

The checked-in IntelliJ gRPC request is:

```text
GRPC localhost:8080/BillingService/CreateBillingAccount
```

```json
{
  "patientId": "87676789",
  "patientName": "Mirna Coliff",
  "email": "mirna@gmail.com"
}
```

Reflection is enabled by:

```properties
grpc.server.reflection-service-enabled=true
```

## Phase 4: Inter-Service Patient-to-Billing Flow

When `patient-service` creates a patient, `PatientService.newPatient(...)`:

1. Checks whether the email already exists.
2. Saves the patient.
3. Calls `BillingServiceGRPCClient.createPatientBillingAcc(...)`.
4. Sends the patient UUID, name, and email over gRPC.
5. Logs the billing response.
6. Returns the patient response DTO.

The default gRPC client settings are:

```properties
billing.service.address=localhost
billing.service.grpc.port=8080
```

For Docker, add environment overrides or JVM properties such as:

```powershell
-e BILLING_SERVICE_ADDRESS=billing-service
-e BILLING_SERVICE_GRPC_PORT=8080
```

Spring property names may also be supplied as `-Dbilling.service.address=billing-service` and `-Dbilling.service.grpc.port=8080`.

## Phase 5: Build, Run, and Test

### Prerequisites

- JDK 25
- Maven
- Docker Desktop
- IntelliJ IDEA or another IDE

### Run locally

Terminal 1:

```powershell
cd billing-service
.\mvnw.cmd spring-boot:run
```

Terminal 2:

```powershell
cd patient-service
.\mvnw.cmd spring-boot:run
```

The wrappers for both modules are `mvnw.cmd`; Maven commands can also be used if Maven is installed globally.

Verify:

```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:4000/api/v1/patients"
```

Swagger UI is available from `patient-service` at:

```text
http://localhost:4000/swagger-ui.html
```

Exact Swagger UI paths can vary by SpringDoc version.

### Build and test

```powershell
cd patient-service
.\mvnw.cmd clean test

cd ..\billing-service
.\mvnw.cmd clean test
```

Both modules contain Spring context tests that verify application startup. The current suite does not contain full REST or gRPC integration assertions.

### Docker build and run

```powershell
docker build -t billing-service:latest ./billing-service
docker build -t patient-service:latest ./patient-service

docker run --name billing-service -p 4001:4001 -p 8080:8080 billing-service:latest
docker run --name patient-service -p 4000:4000 patient-service:latest
```

Run the patient and billing containers on a shared Docker network when calling the billing service by container name:

```powershell
docker network create internal
docker network connect internal patient-service-db
docker network connect internal billing-service
docker network connect internal patient-service
```

Configure the patient container with `BILLING_SERVICE_ADDRESS=billing-service` and `BILLING_SERVICE_GRPC_PORT=8080`.

## Validation and Error Responses

The DTO validation rules include:

- patient name: required, maximum 100 characters;
- email: required and valid;
- address: required;
- date of birth: required;
- registration date: required for create operations.

Examples of handled errors:

- `400 Bad Request` for bean validation failures;
- `400 Bad Request` with `Email` when an email already belongs to another patient;
- `400 Bad Request` with `message` when a patient UUID is not found.

The application returns field names and messages as a JSON map for these failures.

## API Request Files

The repository includes ready-to-run IntelliJ HTTP/gRPC request files:

```text
api-requests/patient-service/create-patient.http
api-requests/patient-service/get-patients.http
api-requests/patient-service/update-patient.http
api-requests/patient-service/delete-patient.http
grpc-requests/billing-service/create-billing-account.http
```

## Current Implementation Notes

- PostgreSQL is documented and the PostgreSQL driver is included, but no active Spring datasource is currently uncommented in `application.properties`.
- H2 dependencies remain in `patient-service`, so the H2 configuration can be enabled for local in-memory development.
- The billing service is a demonstration implementation; account IDs are fixed and not persisted.
- The patient-to-billing gRPC call should be checked against the client parameter order before testing inter-service billing with real patient names and IDs.
- There is no Docker Compose file; containers and database settings must be started manually or orchestrated in IDE configuration.

## Phase 6: KAFKA INTEGRATION

### KAFKA ARCHITECTURE:
![img_1.png](img_1.png)
![img_2.png](img_2.png)
- Kafka is a distributed streaming platform that allows you to publish and subscribe to streams of records, similar to a message queue or enterprise messaging system. It is designed for high throughput and scalability, making it suitable for building real-time data pipelines and streaming applications.
- Kafka Broker: It stores and delivers the messages to the Kafka consumers. It is responsible for receiving messages from producers, storing them, and serving them to consumers.
- Kafka Topic: These are separate event categories. Eg: if patients are created, the event will be published to the topic "patient-created". The consumers can subscribe to this topic to receive the events.
- 