FROM maven:3-eclipse-temurin-25 AS builder

#Setting the working directory inside the Docker image to /app. This is where the application code will be copied and built.
WORKDIR /app

#Copying the pom.xml file to the working directory. The pom.xml file contains the project's dependencies and build configuration.
COPY pom.xml .

# -B is for batch mode, which means that Maven will not ask for any user input during the build process. This is useful when building Docker images, as it allows the build to run without any interactive prompts.
RUN mvn dependency:go-offline -B

#Copying the source code of the application to the working directory inside the Docker image.
COPY src ./src

#Building the application using Maven. This will compile the source code, run tests, and package the application into a jar file, whose name is patient-service-0.0.1-SNAPSHOT.jar.
RUN mvn clean package

#This stage is used to create a smaller final image that only contains the necessary runtime environment and the built application, without including the build tools and source code. This helps reduce the size of the final Docker image.
FROM eclipse-temurin:25-jre AS runner

WORKDIR /app

#The below jar name is the name of the jar file that is generated after building the Spring Boot application. You can find this name in the target directory of your project after running the Maven build command. And the name has been provided according to the pom.xml file of the patient-service module. If you change the version of the application in the pom.xml file, make sure to update the jar name in the Dockerfile accordingly.
COPY --from=builder ./app/target/analytics-service-0.0.1-SNAPSHOT.jar ./analytics-service.jar

EXPOSE 4001
EXPOSE 8080

#Below if the command that will be executed when the Docker container is started. It runs the Spring Boot application using the java -jar command, specifying the name of the jar file that was copied into the container.
ENTRYPOINT ["java","-jar","analytics-service.jar"]