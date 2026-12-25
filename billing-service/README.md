# Patient-Management-Service

## PHASE 3 continuation from patient-service module

### What is gRPC?
- gRPC is a modern, open-source remote procedure call (RPC) framework that can run in any environment. It enables client and server applications to communicate transparently, and makes it easier to build. Mostly it is used for server to server communication. It uses HTTP/2 for transport, Protocol Buffers, as a user agreement language. 
- Here, the response and request will be transmittes direcly as binary data over HTTP/2. It is more efficient than REST API which uses JSON format for request and response.

### Creating Proto file
- Proto file is a file which contains the definition of the service and the messages that will be exchanged between services.
- Here, service is nothing but a method which the other service can call. The messages are the data that will be sent and received by the service.

### Generating gRPC code from Proto file
- Once the proto file is created, we can generate the gRPC code using the protoc compiler. On right side of intellij, there is an option called "Maven". Click on it and expand the module folder. Then click on compile. It will generate the gRPC code in the target folder. The generated code will be in Java and will be used to implement the service.
![img.png](img.png)
![img_1.png](img_1.png)   


---

# Billing Service

The **billing-service** is a Spring Boot microservice in the Patient Management
Service project. It demonstrates service-to-service communication using
**gRPC** and Protocol Buffers. A client sends patient billing information to
the service, and the service returns a billing account ID and status.

At the current stage, this service does not connect to a database or create a
real persistent billing account. It provides the gRPC contract and server
implementation, then returns a demonstration account response:

- `accountId`: `Acct12345`
- `status`: `SUCCESS`

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Application programming language |
| Spring Boot 4.2.1 | Application configuration and runtime |
| gRPC 1.84.1 | Communication between microservices |
| Protocol Buffers 4.29.1 | Binary request and response format |
| grpc-spring-boot-starter 3.1.0 | Registers and starts the gRPC server in Spring Boot |
| Maven | Dependency management and build |
| Docker | Builds and runs the service in a container |

## Ports

| Server | Port | Protocol |
|---|---:|---|
| Spring application | `4001` | HTTP |
| gRPC server | `8080` | HTTP/2 |

The Spring application has no REST controller in the current implementation,
so port `4001` is mainly the Spring Boot application port. Billing operations
are exposed through the gRPC server on port `8080`.

## Project Structure

```text
billing-service/
|-- Dockerfile
|-- pom.xml
|-- img.png
|-- img_1.png
|-- README.md
`-- src/
    |-- main/
    |   |-- java/com/pms/billingservice/
    |   |   |-- BillingServiceApplication.java
    |   |   `-- grpc/BillingGrpcService.java
    |   |-- proto/billing_service.proto
    |   `-- resources/application.properties
    `-- test/java/com/pms/billingservice/
        `-- BillingServiceApplicationTests.java
```

## How the Service Works

```text
gRPC client
    |
    | BillingRequest (patientId, patientName, email)
    v
HTTP/2 and port 8080
    |
    v
BillingServiceImplBase
    |
    v
BillingGrpcService.createBillingAccount(...)
    |
    | Builds a demonstration BillingResponse
    v
gRPC client receives accountId and status
```

### 1. The application starts

`BillingServiceApplication` is the Spring Boot entry point. It starts the Spring
application on port `4001` and starts the gRPC server on port `8080` through
the `grpc-spring-boot-starter` dependency.

### 2. The gRPC contract is loaded

`src/main/proto/billing_service.proto` defines:

- the `BillingService` gRPC service;
- the `CreateBillingAccount` RPC method;
- the `BillingRequest` input message;
- the `BillingResponse` output message.

The Proto 3 contract is:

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

The field numbers (`1`, `2`, and `3`) identify fields in the binary Protocol
Buffer format. They must remain unchanged after clients begin using the
contract because changing them can break communication between existing
versions.

The Java package is `billingservice`, and `java_multiple_files=true` generates
separate Java classes for the request, response, and service.

### 3. Protocol Buffer code is generated

The Maven Protobuf plugin reads `billing_service.proto` during compilation.
It generates:

- `BillingRequest`
- `BillingResponse`
- `BillingServiceGrpc`
- `BillingServiceImplBase`

Generated files are placed in the Maven build output, generally under:

```text
target/generated-sources/protobuf/
```

Generate or refresh the code with:

```powershell
cd billing-service
mvn clean compile
```

This is not normally run manually as a separate step because Maven compilation
during `mvn package` also processes the `.proto` file.

### 4. The client calls the service

A client sends a `BillingRequest` containing:

| Field | JSON name in gRPC request | Description |
|---|---|---|
| `patient_id` | `patientId` | Patient or customer identifier |
| `patient_name` | `patientName` | Patient or customer name |
| `email` | `email` | Contact email |

Example request:

```json
{
  "patientId": "87676789",
  "patientName": "Mirna Coliff",
  "email": "mirna@gmail.com"
}
```

The RPC address used by the example is:

```text
localhost:8080/BillingService/CreateBillingAccount
```

The request example is stored in:

```text
grpc-requests/billing-service/create-billing-account.http
```

### 5. The server handles the RPC

`BillingGrpcService` is annotated with `@GrpcService`, which tells the
gRPC Spring Boot starter to register it as a gRPC server service.

The class extends the generated `BillingServiceImplBase` and overrides
`createBillingAccount(...)`.

When a request arrives, the implementation:

1. Logs that the RPC method was invoked.
2. Logs the received `BillingRequest`.
3. Builds a `BillingResponse` with account ID `Acct12345`.
4. Sets the response status to `SUCCESS`.
5. Sends the response with `respObserver.onNext(response)`.
6. Completes the RPC with `respObserver.onCompleted()`.

Example response:

```json
{
  "accountId": "Acct12345",
  "status": "SUCCESS"
}
```

## Running Locally

### Prerequisites

- Java 25
- Maven
- IntelliJ IDEA or another IDE with Spring and gRPC support

### Run with Maven

```powershell
cd billing-service
mvn spring-boot:run
```

The application is ready when Spring starts successfully. The gRPC server
listens on `8080`.

### Run from IntelliJ IDEA

1. Open the project root.
2. Open `BillingServiceApplication.java`.
3. Run the `BillingServiceApplication` class.
4. Confirm that logs show the gRPC server starting on port `8080`.

### Call the service in IntelliJ

Open:

```text
grpc-requests/billing-service/create-billing-account.http
```

Run the gRPC request. IntelliJ should send it to
`localhost:8080/BillingService/CreateBillingAccount` and display the response.

## Running with Docker

The Dockerfile uses a two-stage build:

1. The Maven stage compiles and packages `billing-service`.
2. The Java runtime stage copies only the built JAR and runs it.

Build the image from the project root:

```powershell
docker build -t billing-service:latest ./billing-service
```

Start the container:

```powershell
docker run --name billing-service -p 4001:4001 -p 8080:8080 billing-service:latest
```

The container exposes:

- Spring Boot on `http://localhost:4001`
- gRPC on `localhost:8080`

Stop and remove the container:

```powershell
docker rm -f billing-service
```

## Why gRPC Is Used

REST generally sends JSON over HTTP and is useful for browser-facing APIs.
This billing service demonstrates gRPC, which is commonly used for
server-to-server communication.

gRPC uses HTTP/2 and Protocol Buffers. The binary message format is smaller and
faster than text-based JSON, and the `.proto` file acts as a shared, strongly
typed contract for both the client and server.

## gRPC Reflection

gRPC reflection is enabled in `application.properties`:

```properties
grpc.server.reflection-service-enabled=true
```

Reflection allows compatible gRPC tools to discover available services and
messages without an additional manually generated client descriptor.

## Configuration

`src/main/resources/application.properties` contains:

```properties
spring.application.name=billing-service
server.port=4001
grpc.server.port=8080
grpc.server.reflection-service-enabled=true
logging.level.root=info
```

## Build and Test

Build the module and run its tests:

```powershell
cd billing-service
mvn clean package
```

The current test suite contains a Spring context test. It verifies that the
Spring application context can start, but it does not yet test the gRPC method
or a database operation.

## Future Implementation

The current service is a gRPC foundation. Typical next work includes:

- generating account IDs dynamically instead of returning `Acct12345`;
- creating a billing entity and repository;
- validating the patient ID, name, and email;
- storing billing accounts in PostgreSQL;
- returning success or appropriate gRPC error statuses;
- handling duplicate or missing patient records;
- creating a gRPC client inside `patient-service`;
- calling `CreateBillingAccount` when a patient is created;
- adding unit and integration tests for the RPC method;
- adding Docker Compose configuration for the microservices and database.

## Troubleshooting

**Connection refused on port 8080**

- Confirm `BillingServiceApplication` is running.
- Check that another process is not using port `8080`.
- Confirm `grpc.server.port=8080` is present in `application.properties`.

**The `.proto` classes are missing**

Run Maven compilation:

```powershell
mvn clean compile
```

Then refresh or reload the Maven project in the IDE.

**The RPC method is not found**

- Confirm the client method name is `CreateBillingAccount`.
- Confirm the client service name is `BillingService`.
- Confirm the service is running on port `8080`.
- Confirm gRPC reflection is enabled.

**Docker build cannot find the JAR**

The JAR name in `Dockerfile` must match the Maven artifact and version:

```text
billing-service-0.0.1-SNAPSHOT.jar
```
