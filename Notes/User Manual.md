# Patient Management System - User Manual

## 1. Introduction

This manual describes how to set up and use the Patient Management Service, a full-stack Java application built with Spring Boot.

The application is developed in two phases:

1. **Phase 1:** Build a Spring Boot application with patient CRUD operations.
2. **Phase 2:** Run PostgreSQL in a Docker container.

## 2. Prerequisites

Before starting, ensure that the following tools are installed:

- Java Development Kit (JDK)
- Maven
- Docker Desktop
- An IDE such as IntelliJ IDEA
- PostgreSQL, if connecting to the database outside Docker

## 3. Phase 1 - Spring Boot Application

### 3.1 Project Setup

For project setup instructions, dependencies, and technical explanations, refer to:

`Patient-Management-Service/patient-service/README.md`

![Spring Boot project setup](../patient-service/img.png)

### 3.2 Application Structure

The application separates responsibilities across the following layers:

| Layer | Responsibility |
| --- | --- |
| Controller | Receives HTTP requests and returns responses |
| Service | Contains the application's business logic |
| Repository | Performs database operations |
| Entity | Represents a database table |
| DTO | Transfers data between application layers |
| Mapper | Converts entities to DTOs and DTOs to entities |

### 3.3 Create the Patient Service Module

1. Create the `patient-service` module inside the Patient Management Service project.
2. Add the required dependencies to `patient-service/pom.xml`:
   - Spring Web
   - Spring Data JPA
   - H2 database
   - Spring Boot DevTools
   - H2 database console
   - Spring Validation
   - PostgreSQL JDBC driver
3. Create the `Patient` entity class. This class represents the patient table in the database.
4. Configure the application in `src/main/resources/application.properties`.
5. Create `src/main/resources/data.sql`. Spring Boot uses this file to initialize the database when `spring.sql.init.mode=always` is enabled.

### 3.4 Create the Application Layers

1. Create the repository interface.
   - Extend `JpaRepository`.
   - Use it to perform CRUD operations on the `Patient` entity.
2. Create the service class.
   - Add the application's business logic.
   - Use the repository to access patient data.
3. Create the DTO classes.
   - Use DTOs to transfer patient data between the service and controller layers.
   - Keep database entities separate from API request and response models.
4. Create `PatientMapper`.
   - Convert `Patient` entities to response DTOs.
   - Convert request DTOs to `Patient` entities.
5. Create the controller class.
   - Handle incoming HTTP requests.
   - Call the service layer.
   - Return appropriate HTTP responses.

### 3.5 Start-Up Flow

1. The Spring Boot application starts.
2. The H2 in-memory database is initialized.
3. JPA initializes the entity mappings.
4. Spring executes `data.sql`.
5. Initial patient records are inserted into the database.

Because `spring.jpa.defer-datasource-initialization=true` is configured, SQL initialization is deferred until after JPA creates the database schema.

![Spring Boot start-up flow](../patient-service/img_1.png)

### 3.6 Request Flow

1. The client sends an HTTP request.
2. The controller receives the request.
3. Validation rules are applied to the request data.
4. The controller calls the service.
5. The service calls the repository when database access is required.
6. The repository returns a database entity.
7. The mapper converts the entity to a DTO.
8. The controller returns the response to the client.

![Spring Boot request flow](../patient-service/img_2.png)

### 3.7 Validation Groups

Validation groups control which validation rules apply to a specific request.

Use a separate validation group for create operations if create and update operations have different validation requirements.

![Validation groups flow](../patient-service/img_3.png)

## 4. Phase 2 - Docker and PostgreSQL

### 4.1 PostgreSQL Docker Container

The PostgreSQL container uses the official `postgres:latest` image.

Docker pulls the image automatically if it is not already available locally.

![Docker container configuration](img.png)

### 4.2 Container Configuration

Configure the container with the following values:

| Setting | Value | Description |
| --- | --- | --- |
| Container name | `patient-service-db` | Name assigned to the PostgreSQL container |
| Host port | `5000` | Port exposed by the host machine |
| Container port | `5432` | Default PostgreSQL port |
| PostgreSQL user | `admin` | Database administrator username |
| PostgreSQL password | `admin` | Database administrator password |
| PostgreSQL database | `patientdb` | Database created when the container starts |
| Docker network | `internal` | Network used for container communication |

To access PostgreSQL from the host machine, connect to:

```text
localhost:5000
```

Docker maps host port `5000` to container port `5432`.

![PostgreSQL container settings](img_1.png)

### 4.3 Bind Mount

Configure a bind mount to persist PostgreSQL data outside the container.

| Location | Path |
| --- | --- |
| Host machine | `E:\Veena\JAVA - FullStack Application\Patient-Management-Service\db-volumes\patient-service-db` |
| Docker container | `/var/lib/postgresql` |

The host path stores the database files. The container path is where PostgreSQL stores its data.

The bind mount preserves database data if the container is removed. Recreate the container and reuse the same host path to recover the existing data.

### 4.4 Docker Network

Create or use a Docker network named `internal`.

Containers connected to the same network can communicate with each other. Containers outside the network cannot access the PostgreSQL container through the internal network.

***Here, we haven't created a Docker file for the patient-service-db, because we are using the official PostgreSQL image from Docker Hub.***

***But for our Spring Boot application, we need to first create a Docker file(Instructions to build an image), Docker used this info to build an image. Then Docker container, which is the running instance of the image.***