BACKEND SETUP (NO MAVEN / NO GRADLE)

This source uses Spring Boot 3.x, Spring Web, Spring Data JPA, and MySQL Connector/J.
Java 17 or newer is required.

1. Run database/job_tracker.sql in MySQL Workbench.
2. Update spring.datasource.username and spring.datasource.password in:
   src/com/jobtracker/../resources/application.properties
   (The file is at src/main/resources in a conventional layout; move resources there if desired.)
3. Add the following libraries to IntelliJ Project Structure > Modules > Dependencies:
   - Spring Boot 3.x runtime and its transitive dependencies
   - spring-boot-starter-web
   - spring-boot-starter-data-jpa
   - mysql-connector-j
   - jakarta.persistence-api (normally supplied by Spring Boot dependencies)
4. Mark backend/src as Sources Root and backend/src/main/resources (if using that layout) as Resources Root.
5. Run JobTrackerApplication.

Important:
Spring Boot has many transitive dependencies. Without Maven or Gradle, IntelliJ cannot automatically resolve
them from the starter names. You must add the actual compatible JAR files manually. This is why a build tool
is normally used. No pom.xml or build.gradle is included in this project.
