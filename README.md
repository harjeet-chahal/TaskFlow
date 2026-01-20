# TaskFlow - Microservices Task Management Platform

**TaskFlow** is a robust, scalable backend system designed to demonstrate best practices in modern **Microservices Architecture**. Built with **Java 17** and **Spring Boot 3**, it features a fully distributed system with dedicated services for authentication, user management, and task operations, each with its own isolated **PostgreSQL** database.

This project emphasizes **security**, **scalability**, and **clean code** principles, implementing stateless **JWT authentication**, centralized error handling, and comprehensive **Docker** orchestration.

---

## 🏗 Architecture

TaskFlow adopts a shared-nothing microservices architecture where each service owns its data and logic.

```mermaid
graph TD
    Client[Client / Frontend]
    
    subgraph Infrastructure
        AuthDB[(Auth DB)]
        UserDB[(User DB)]
        TaskDB[(Task DB)]
    end

    subgraph Microservices
        AuthService[Auth Service :8082]
        UserService[User Service :8083]
        TaskService[Task Service :8081]
    end

    Client -->|Login/Register| AuthService
    Client -->|Manage Profile| UserService
    Client -->|Manage Tasks| TaskService

    AuthService --> AuthDB
    UserService --> UserDB
    TaskService --> TaskDB
```

- **Stateless Design**: No server-side sessions.
- **Database per Service**: Strict data isolation using dedicated PostgreSQL instances.
- **Containerization**: Fully Dockerized environment using Docker Compose.

---

## 🛠 Tech Stack

- **Core**: Java 17, Spring Boot 3.2.1
- **Security**: Spring Security 6, JWT (JJWT API)
- **Data**: Spring Data JPA, Hibernate, PostgreSQL
- **Testing**: JUnit 5, Mockito, MockMvc, AssertJ, H2 Database (In-Memory)
- **Infrastructure**: Docker, Docker Compose
- **Tools**: Maven, Lombok, MapStruct

---

## 🔐 Security & Identity

Security is a first-class citizen in TaskFlow. The system uses a **Stateless JWT (JSON Web Token)** implementation.

1.  **Authentication**: The **Auth Service** verifies credentials and issues a signed JWT containing the user's `email`, `userId`, and `role`.
2.  **Authorization**: The **Task** and **User** services statelessly validate verify requests by checking the JWT signature against a shared secret key.
3.  **Context**: Validated user identity is extracted into the `SecurityContext`, enabling granular permission checks (e.g., *only a task owner can update their task*).

---

## 🚀 Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 17 & Maven (for local development/testing)

### Quick Start (Docker)
The entire system (Apps + Databases) can be launched with a single command.

```bash
# 1. Build the application JARs
mvn clean install

# 2. Start the infrastructure
docker-compose up --build
```

The services will be available at:
- **Auth Service**: `http://localhost:8082`
- **User Service**: `http://localhost:8083`
- **Task Service**: `http://localhost:8081`

---

## 🔌 API Reference

### Auth Service (`:8082`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/auth/register` | Register a new user & receive JWT |
| `POST` | `/api/v1/auth/login` | Authenticate user & receive JWT |

### User Service (`:8083`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/users` | Create/complete user profile |
| `GET` | `/api/v1/users/{id}` | Get user profile details |

### Task Service (`:8081`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/tasks` | Create a new task (Default: CREATED) |
| `GET` | `/api/v1/tasks/user/{userId}` | Get all tasks for a specific user |
| `PUT` | `/api/v1/tasks/{id}/status` | Update task status (Owner Only) |

---

## 🧪 Testing

The project includes a comprehensive test suite covering Unit (Service Layer) and Integration (Controller Layer) tests. All tests run against an isolated **H2 In-Memory Database** to ensure speed and reliability without polluting the development environment.

```bash
# Run all tests
mvn test
```

### Key Test Features
- **MockMvc**: Verifies HTTP status codes and JSON response bodies.
- **Security Mocking**: Simulates authenticated users using `@WithMockUser`.
- **Validation Testing**: Ensures API rejects invalid inputs with proper 400 errors.
