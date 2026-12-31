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

## Latest Project Updates

### 1. Analytics service

The project now contains a third Spring Boot module, `analytics-service`, on REST port `4002`. It is a Kafka consumer application that listens for patient events and currently processes them by logging the event details.

| Setting | Value |
|---|---|
| Module | `analytics-service` |
| REST port | `4002` |
| Java | 25 |
| Spring Boot | 4.2.1 |
| Kafka topic | `patient` |
| Consumer group | `analytics-service` |
| External Kafka listener | `localhost:9094` |
| Docker Kafka listener | `kafka:9092` |

The module uses:

- `spring-boot-starter-kafka` for Kafka listener support;
- `spring-boot-starter-webmvc` for the Spring Boot application;
- `spring-kafka-test` and `spring-webmvc-test` for test dependencies;
- `protobuf-java` to deserialize patient events;
- the `protobuf-maven-plugin` to generate Java classes from `patient_event.proto`.

`AnalyticsServiceApplication` is the Spring Boot entry point. `KafkaConsumer.consumerEvent(byte[])` is annotated with `@KafkaListener(topics = "patient", groupId = "analytics-service")`. It deserializes each Kafka message with `PatientEvent.parseFrom(...)`, then logs the patient ID, patient name, email, and event type. Invalid Protocol Buffer payloads are caught as `InvalidProtocolBufferException` and logged as errors.

### 2. Patient event contract

Both `patient-service` and `analytics-service` contain the same `src/main/proto/patient_event.proto` contract:

```proto
syntax="proto3";

package patient.events;
option java_multiple_files=true;

message PatientEvent {
  string patient_id = 1;
  string patient_name = 2;
  string patient_email = 3;
  string event_type = 4;
}
```

The Maven Protobuf build generates Java classes in the `patient.events` package. `java_multiple_files=true` generates separate Java classes for the message and related classes instead of enclosing them in one outer class.

### 3. Kafka producer in patient-service

`patient-service/src/main/java/com/pms/patientservice/kafka/KafkaProducer.java` publishes an event after a patient is saved.

The configured event:

- `patient_id` is the patient's UUID converted to a string;
- `patient_name` is the patient's name;
- `patient_email` is the patient's email;
- `event_type` is `PATIENT_CREATED`.

The event is serialized with `PatientEvent.toByteArray()` and sent by `KafkaTemplate<String, byte[]>` to the `patient` topic. Kafka is configured with `StringSerializer` for keys and `ByteArraySerializer` for values. Producer failures are logged and do not throw a new application exception because the send call is wrapped in an exception handler.

The patient creation flow is now:

```text
Patient REST create request
  -> save Patient to the patient database
  -> create billing account through gRPC
  -> build and publish PatientEvent
  -> send event to Kafka topic "patient"
  -> analytics-service Kafka listener consumes and logs the event
```

`KafkaProducer` is constructor-injected into `PatientService`, and `sendEvent(p)` is invoked after the billing gRPC call and before the REST DTO is returned.

### 4. Kafka configuration

Patient-service Kafka settings are in `patient-service/src/main/resources/application.properties`:

```properties
spring.kafka.bootstrap-servers=localhost:9094
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.ByteArraySerializer
spring.kafka.consumer.auto-offset-reset=earliest
```

`localhost:9094` is used when the application runs directly on Windows and connects to the Docker-published external Kafka listener. When the patient service runs inside Docker, override the bootstrap servers:

```properties
spring.kafka.bootstrap-servers=kafka:9092
```

Analytics-service Kafka settings are in `analytics-service/src/main/resources/application.properties`:

```properties
spring.kafka.bootstrap-servers=localhost:9094
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.ByteArrayDeserializer
spring.kafka.consumer.auto-offset-reset=earliest
```

The application also enables Kafka and Apache Kafka consumer debug logging:

```properties
logging.level.org.springframework.kafka=DEBUG
logging.level.org.apache.kafka.clients.consumer.internals=DEBUG
```

### 5. Billing account persistence

The billing service now persists billing accounts instead of returning only a fixed demonstration response.

`BillingAccounts` is a JPA entity with:

| Field | Java type | Purpose |
|---|---|---|
| `s_no` | `Integer` | Auto-generated database primary key |
| `uhid` | `UUID` | Patient UUID supplied by the gRPC request |
| `account_id` | `String` | Generated account identifier |
| `account_status` | `String` | `success` or `fail` |
| `date_of_action` | `LocalDate` | Date the account was created |

`BillingRepo` extends `JpaRepository<BillingAccounts, Integer>`. `BillingService.createBillingAccount(UUID)`:

1. Generates an account number through `BillingHelperServices`;
2. Sets the patient UUID, status, and action date on `BillingAccounts`;
3. Saves the entity through `BillingRepo`;
4. Returns the saved entity to the gRPC service.

`BillingHelperServices.generateAccNo(UUID)` extracts the final hyphen-separated segment of the UUID and uses it as the account number. If the UUID cannot be processed, it returns an empty string and the billing account is marked with `status = "fail"` and an empty `account_id`.

The gRPC handler now obtains the patient UUID from `BillingRequest`, calls `BillingService.createBillingAccount(...)`, saves the result, and returns the saved `account_id` and `account_status` in `BillingResponse`.

### 6. Billing database configuration

The billing service now uses an in-memory H2 database by default:

```properties
spring.datasource.url=jdbc:h2:mem:billing_database
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=billing_user
spring.datasource.******
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
```

The H2 console is available at `/h2-console` for local development. The PostgreSQL and H2 dependencies remain available for switching database implementations.

### 7. Docker support for analytics-service

A multi-stage `analytics-service/Dockerfile` has been added. It:

1. Uses `maven:3-eclipse-temurin-25` as the build stage;
2. Runs `mvn dependency:go-offline -B`;
3. Copies `pom.xml` and `src`;
4. Runs `mvn clean package`;
5. Copies `analytics-service-0.0.1-SNAPSHOT.jar` into `eclipse-temurin:25-jre`;
6. Starts it with `java -jar analytics-service.jar`.

Build and run the analytics service:

```powershell
docker build -t analytics-service:latest ./analytics-service

docker run -d --name analytics-service `
  --network internal `
  -p 4002:4002 `
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 `
  analytics-service:latest
```

Start the Kafka and application containers together:

```powershell
docker start kafka billing-service patient-service analytics-service
```

The current `analytics-service` Dockerfile should expose the application's configured REST port `4002`; the existing Dockerfile currently contains `EXPOSE 4001` and `EXPOSE 8080`, which do not match `server.port=4002` and should be corrected before relying on those image metadata values.

### 8. Dockerized Kafka configuration

The Kafka container uses two listeners:

| Listener | Address | Used by |
|---|---|---|
| Docker listener | `kafka:9092` | Containers on the `internal` Docker network |
| External listener | `localhost:9094` | Applications running directly on the Windows host |

The single-broker Kafka container uses the following internal-topic and consumer-group settings:

| Environment variable | Value | Purpose |
|---|---:|---|
| `KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR` | `1` | Sets the replication factor for Kafka's internal `__consumer_offsets` topic. |
| `KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR` | `1` | Sets the replication factor for Kafka's internal transaction-state topic. |
| `KAFKA_TRANSACTION_STATE_LOG_MIN_ISR` | `1` | Requires at least one in-sync replica for transaction-state log writes. |
| `KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS` | `0` | Avoids the initial consumer rebalance delay for local development. |

The warning:

```text
INVALID_REPLICATION_FACTOR: Unable to replicate the partition 3 time(s):
The target replication factor of 3 cannot be reached because only 1 broker is registered
```

was caused by Kafka expecting a replication factor of `3`, the usual default for multi-broker clusters, while this project runs only one broker. Kafka uses `__consumer_offsets` to store committed consumer offsets. Setting `KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1` allows that internal topic to have one replica in the single-broker environment.

The two transaction settings keep transaction-state metadata compatible with the one-broker cluster. `KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS=0` disables the initial rebalance wait, making local consumer startup faster.

Add all four settings to the Kafka container command:

```powershell
-e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 `
-e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 `
-e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 `
-e KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS=0
```

These settings belong only on Kafka broker startup. They are not Spring Boot properties and should not be added to `patient-service` or `analytics-service`.

Docker environment overrides are therefore required for in-container Spring applications:

```powershell
-e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
```

For a patient service container, use:

```powershell
-e SPRING_DATASOURCE_URL=jdbc:postgresql://patient-service-db:5432/db `
-e BILLING_SERVICE_ADDRESS=billing-service `
-e BILLING_SERVICE_GRPC_PORT=8080 `
-e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
```

For an analytics service container, use:

```powershell
-e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
```

### 9. gRPC client configuration update

`BillingServiceGRPCClient` now builds the request with:

```java
BillingRequest.newBuilder()
    .setEmail(email)
    .setPatientId(patient_id)
    .setPatientName(patient_name)
    .build();
```

The client and server should use the same field semantics:

- `patientId` receives the patient UUID;
- `patientName` receives the patient name;
- `email` receives the patient email.

The blocking gRPC stub waits for the `BillingResponse` before patient creation continues. The method logs the patient ID and server response for troubleshooting.

### 10. Dependency and build updates

Latest dependency changes include:

| Dependency | Purpose |
|---|---|
| `spring-boot-starter-kafka` | Kafka producer in patient-service and consumer in analytics-service |
| `spring-kafka-test` | Kafka test support |
| `protobuf-java` 4.29.1 | Java Protocol Buffer serialization |
| `os-maven-plugin` 1.7.0 | Detects the operating-system Maven classifier |
| `protobuf-maven-plugin` 0.6.1 | Generates Java classes from `.proto` files |
| `protoc` 3.25.5 | Protocol Buffer compiler |
| `protoc-gen-grpc-java` 1.68.1 | Generates Java gRPC classes |

The patient and analytics modules now compile the `patient_event.proto` contract during Maven builds. Generated classes are written to `target/generated-sources/protobuf/` and should not be committed as source or edited manually.

### 11. Available service endpoints after the latest integration

| Service | REST port | Protocol port | Health/configuration |
|---|---:|---:|---|
| `patient-service` | `4000` | - | `/api/v1/patients`, Swagger UI |
| `billing-service` | `4001` | gRPC `8080` | `BillingService/CreateBillingAccount` |
| `analytics-service` | `4002` | - | Kafka consumer, no REST endpoint implemented |
| PostgreSQL | `5000` | PostgreSQL `5432` | Docker-published host port |
| Kafka | `9094` external | `9092` internal | `localhost:9094` on Windows, `kafka:9092` in Docker |

The complete Kafka and Docker setup commands are documented in `DOCKER-COMMANDS.md`.