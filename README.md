# Student Grades Management System (Group 12)

This Spring Boot application provides a role-based grade management backend for administrators, teachers, and students. It uses JWT authentication, H2 in-memory storage, and Spring Data REST to expose partial CRUD endpoints.

---
## Installation & Setup

1. **Prerequisites**: JDK 21 and Maven (or the included `mvnw` wrapper).
2. **Install dependencies & run tests**:
   ```bash
   cd comp0010_coursework_group12
   mvn clean install
   ```
3. **Run the application** (H2 in-memory DB, port 2800):
   ```bash
   mvn spring-boot:run
   ```
4. **API documentation**: Once running, open `http://localhost:2800/swagger-ui.html` for interactive docs. 
5. **Frontend (Vite + React) dev server**:
   ```bash
   cd cw-frontend-javascript
   npm install
   npm run dev
   ```
   The UI expects the backend at `http://localhost:2800`. Update the frontend API base URL if you run the backend on a different port or host.
---

## Quickstart and Credentials (IMPORTANT)

- **Admin**(change in `application.properties`): 
  - Username: `admin`  
  - Password: `12345678`
- **Teacher**(created when you add a module as ADMIN): 
  - Username: teacher.teacherUsername  
  - Password: `teach-{moduleCode}` .
- **Student** (created when you add a student as ADMIN): 
  - Username: student.username  
  - Password: `password`
## Project Review

- **Tech stack**: Spring Boot 3.5, H2 for in-memory storage, JWT for stateless auth, Lombok for boilerplate reduction, Spring Data REST for quick CRUD exposure, and SpringDoc for API docs.
- **Code quality**: Checkstyle, SpotBugs, and JaCoCo are enforced during the Maven build; coverage must meet 90% line ratio.
- **Data model**: Tables for `user_account`, `student`, `module`, `grade`, and `registration` with relational constraints. User accounts link to students/teachers by username.
---

## Features
- Basic features include adding/deleting/editing/querying 
data of students, modules, registration and grades. 
- Computes and gives metadata like average grade on modules.
Additionally, you can... 
- Login as teachers/administrators to acquire different access
- Batch-By-excel:
  Add multiple grades by uploading an excel,
  provides a template excel in a friendly format for user to download.
  It is exclusively used by admin
- REALLY send email to students, notifying them about their grades and average grade.
 
---
## Content of `pom.xml`
### Dependencies

| GroupId / ArtifactId | Version | Purpose |
| --- | --- | --- |
| org.springframework.boot:spring-boot-starter-web | Inherited | REST API and web starter |
| org.springframework.boot:spring-boot-starter-test | Inherited (test scope) | Testing utilities (JUnit, Mockito, etc.) |
| org.springframework.boot:spring-boot-starter-data-jpa | Inherited | JPA + Hibernate persistence |
| org.springframework.boot:spring-boot-starter-data-rest | Inherited | Auto-generated REST endpoints for repositories |
| com.h2database:h2 | Runtime | In-memory database for dev/test |
| org.springframework.boot:spring-boot-devtools | Runtime | Hot reload for development |
| org.springdoc:springdoc-openapi-starter-webmvc-ui | 2.8.14 | Swagger UI and OpenAPI documentation |
| org.springframework.boot:spring-boot-starter-security | Inherited | Security configuration and password encoding |
| org.projectlombok:lombok | Provided | Boilerplate reduction (getters/setters, logging) |
| org.springframework.boot:spring-boot-starter-mail | Inherited | Email support |
| io.jsonwebtoken:jjwt-api | 0.12.6 | JWT token generation/validation APIs |
| io.jsonwebtoken:jjwt-impl | 0.12.6 (runtime) | JWT implementation |
| io.jsonwebtoken:jjwt-jackson | 0.12.6 (runtime) | Jackson serializer for JWT payloads |
| org.springframework.security:spring-security-test | Inherited (test scope) | Security testing helpers |
| org.apache.poi:poi-ooxml | 5.2.5 | Excel parsing for grade imports |
| org.springframework.boot:spring-boot-starter-validation | Inherited | Bean validation support |

### Build Plugins

| Plugin | Version | Key configuration |
| --- | --- | --- |
| maven-compiler-plugin | 3.14.0 | Java release 21 with Lombok annotation processor |
| spring-boot-maven-plugin | Inherited | Package and run Spring Boot app |
| maven-checkstyle-plugin | 3.4.0 | Uses `google_checks.xml`; fails build on violations |
| spotbugs-maven-plugin | 4.8.6.0 | Static analysis with `High` threshold |
| jacoco-maven-plugin | 0.8.12 | Coverage agent, reports, and 90% line coverage rule |
| maven-site-plugin | 3.20.0 | Site generation (plugin management and reporting) |
| maven-project-info-reports-plugin | 3.6.2 | Project info reports |
| maven-javadoc-plugin | 3.10.0 | Javadoc generation with doclint enabled except missing comments |