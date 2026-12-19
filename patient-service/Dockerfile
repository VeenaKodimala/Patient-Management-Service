FROM maven:3-eclipse-temurin-25 AS builder

WORKDIR /app

COPY pom.xml .

# -B is for batch mode, which means that Maven will not ask for any user input during the build process. This is useful when building Docker images, as it allows the build to run without any interactive prompts.
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package

FROM eclipse-temurin:25-jre AS runner

WORKDIR /app

#The below jar name is the name of the jar file that is generated after building the Spring Boot application. You can find this name in the target directory of your project after running the Maven build command. And the name has been provided according to the pom.xml file of the patient-service module. If you change the version of the application in the pom.xml file, make sure to update the jar name in the Dockerfile accordingly.
COPY --from=builder ./app/target/patient-service-0.0.1-SNAPSHOT.jar ./patient-service.jar

EXPOSE 4000

#Below if the command that will be executed when the Docker container is started. It runs the Spring Boot application using the java -jar command, specifying the name of the jar file that was copied into the container.
ENTRYPOINT ["java","-jar","patient-service.jar"]




