# build stage
# compile and build code here
# use container with java and maven pre-installed
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# set working directory to main directory in container
WORKDIR /app

# copy all files from repository into container
COPY . .

# create jar files with maven
RUN mvn clean package

# rename main jar file to runner
RUN mv /app/target/*-with-dependencies.jar /app/target/runner.jar

# package stage
# put packaged code into smaller container
# use container with java pre-installed
FROM eclipse-temurin:17-jre-jammy

# copy packaged files from builder container into container
COPY --from=builder /app/target/*.jar /app/

# set entrypoint of container to jar file
ENTRYPOINT ["java", "-jar", "/app/runner.jar"]
