# Multi-Tenant Task Management Service

A backend task management application built using **Java, Spring Boot, Spring Security, and PostgreSQL**. The project explores multi-tenant application architecture, secure authentication, role-based authorization, and tenant-scoped task management.

## Tech Stack

- **Backend:** Java 17, Spring Boot
- **Security:** Spring Security, JWT Authentication
- **Database:** PostgreSQL
- **Persistence:** Spring Data JPA, Hibernate
- **Build Tool:** Maven
- **Architecture:** RESTful APIs, Multi-Tenant Design

## Key Features

### Multi-Tenant Architecture
- Supports multiple organizations (tenants) within a shared application.
- Associates users and tasks with their respective tenants.
- Uses authenticated tenant context to scope supported data operations.
- Designed to prevent unauthorized cross-tenant data access.

### Authentication & Security
- JWT-based authentication.
- Role-based access control (RBAC).
- Permission-based authorization.
- Refresh token management with SHA-256 token hashing.
- Custom security filters and authentication exception handling.

### Task Management
- Create and manage tasks.
- Assign tasks to users.
- Manage task status and priority.
- Retrieve tasks through tenant-scoped operations.

### User and Role Management
- Tenant and user management.
- Role creation and permission assignment.
- User-role associations.
- Authorization based on assigned permissions.

## Project Structure

```text
src/main/java/com/taskservice/multitenanttaskservice/
├── auth/
├── controller/
│   ├── security/
│   ├── task/
│   ├── tenant/
│   └── user/
├── dto/
├── entity/
├── exception/
├── repository/
├── security/
│   ├── config/
│   ├── filter/
│   ├── service/
│   └── utils/
├── service/
└── utils/
```

## Getting Started

### Prerequisites

- Java 17 or the version required by `pom.xml`
- PostgreSQL
- Maven or Maven Wrapper

### Configuration

Create `src/main/resources/application.properties` and configure the following:

```properties
spring.application.name=multi-tenant-task-service
server.port=${SERVER_PORT:8080}

spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:5432/${DB_NAME}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

jwt.key=${JWT_KEY}
```

Set the environment variables `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_KEY` before starting the application.

Never commit real database passwords or JWT signing secrets.

### Build and Run

On Windows:

```bash
mvnw.cmd clean package
mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw clean package
./mvnw spring-boot:run
```

The application runs on port `8080` by default unless `SERVER_PORT` is configured.

## Security Considerations

Multi-tenant systems must validate tenant ownership on every data access and mutation, including task assignment, updates, and user lookups.

This project is intended for backend learning and portfolio demonstration.
Production deployment requires additional security testing, database migration management, and environment-specific configuration.


## Author

**Raju Verma**

Java Backend Developer
