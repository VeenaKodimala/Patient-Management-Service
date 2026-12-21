## Steps to create a Spring Boot application for Patient Management Service:

![img.png](img.png)

### PHASE-1 : Creating Patient-service REST API's

1. Create patient-service module inside "Patient Management Service" project.
2. Add the following dependencies in the pom.xml file of patient-service module:
   - spring web
   - spring jpa
   - h2 database (for in-memory database)
   - spring dev tools (for testing)
   - h2console (for H2 database console)
   - h2database (for H2 database)
   - validations (for validation)
   - postgres driver (for PostgreSQL database, future use)
3. Create a Patient entity class which is the DB table in H2 DB.
4. Add the necessary application.properties configurations for running the spring application.
5. When the application starts, due to "spring.sql.init.mode=always" in application.properties, the data.sql file will be executed to create the patient table and insert initial data into it. The name of the file should definitely be data.sql, as Spring Boot automatically looks for this file to initialize the database and insert.
6. Now we have, ENTITY onj. Next, we have to create a REPOSITORY interface which will extend JpaRepository. This interface will provide CRUD operations for the Patient entity.
7. Next, we have to create a SERVICE class which will contain the business logic for the Patient entity. This class will use the PatientRepository to perform CRUD operations.
8. Now, model is for repo layer, we need to create a similar model for service layer. This is called DTO (Data Transfer Object). Create a PatientDTO class which will be used to transfer data between the service and controller layers.
9. The model from repo layer will be converted to DTO in the service layer. For this, we will create a utility class called PatientMapper which will contain methods to convert between Patient model and PatientDTO.
10. Next we create a Controller class which will handle the HTTP requests and responses. This class will use the PatientService to perform CRUD operations and return the appropriate responses.

### Flow of Execution, when we click on Run button in Spring Boot application:
- The Spring Boot application starts and initializes the H2 in-memory database.
- Because of **spring.jpa.defer-datasource-initialization=true**, the data.sql file execution is deferred until after the JPA entities are initialized. This ensures that the database schema is created before any data is inserted.
- The data.sql file is executed to insert initial data into the patient table.

#### Start up Flow of Spring Boot application:
![img_1.png](img_1.png)

#### Request flow of Spring Boot application:
![img_2.png](img_2.png)

#### How validation groups work in Spring Boot application:
![img_3.png](img_3.png)

### PHASE-2 : Integrating DOCKER with Spring Boot application

- Create a Docker Image for PostGresql database using the official Postgres Docker image(top 3 dots -> Edit -> + -> Docker Image -> provide the necessary configs). Make sure Docker desktop is running on your machine.
- Create a Docker file in the patient-service module to create a Docker image for the Spring Boot application. The Dockerfile should contain the necessary instructions to build the image. So, the flow is from Docker file -> Docker image -> Docker container.
- Next, start both the DB and application docker containers.

### PHASE - 3: Multiple Microservices, and their communication using GRPC
- Client and server communication: RestAI, communication between microservices using GRPC.
- This will further be continued in billing-service module.
