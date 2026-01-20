# TaskFlow - Interview Preparation Notes

## 🏗 Why Microservices?
- **Independent Scalability**: Each service (Auth, User, Task) can be scaled independently based on demand (e.g., Task Service might experience higher load than User Service).
- **Fault Isolation**: If the Task Service fails, users can still log in or view their profiles; the entire system doesn't go down.
- **Technology Flexibility**: Different services could technically use different languages or databases if needed (Polyglot persistence).
- **Organizational alignment**: Enables small, autonomous teams to own specific domains (e.g., a "User Team" vs. a "Task Team").

## 🔐 How JWT Authentication Works
1.  **Issuance**: The **Auth Service** verifies credentials (email/password). Upon success, it creates a JSON Web Token (JWT).
2.  **Payload**: The token embeds the user's identity (`userId`, `email`, `role`) and an expiration time as "Claims".
3.  **Signing**: The Auth Service signs the token using a secret key (HMAC-SHA256). This prevents tampering.
4.  **Verification**: Other services (**Task**, **User**) do not call the Auth Service or check a session database. They simply use the same **Secret Key** to mathematically verify the signature. If valid, they trust the claims inside.

## 🟢 Why Stateless?
- **Scalability**: Since there is no session state stored on the server (e.g., in memory or a specific machine), any request can be handled by any instance of a service. This makes horizontal scaling behind a Load Balancer trivial.
- **Simplicity**: Removes the need to manage distributed session stores (like Redis for sessions) or sticky sessions.
- **RESTful**: Aligns with REST principles where each request contains all necessary information to process it.

## 💾 Data Consistency Handling
- **Database per Service**: Each service owns its own logical database (`taskflow_task`, `taskflow_user`). Other services cannot read/write directly to another's DB only via APIs.
- **Trade-offs**: We lose ACID transactions across services (no cross-database JOINs).
- **Handling Inconsistency**:
    - Current Approach: "Check-then-Act" via API calls (e.g., Task Service *could* call User Service to validate a user exists, though currently it trusts the JWT claims).
    - Production approach: **Eventual Consistency**. We would use Event-Driven Architecture (e.g., Kafka/RabbitMQ). When a User is deleted, the User Service publishes a `UserDeleted` event, and the Task Service listens to delete related tasks.

## 📈 Scaling in Production
- **Orchestration**: Deploy to **Kubernetes (K8s)** or AWS ECS to manage container lifecycles and auto-scaling.
- **Load Balancing**: Use an API Gateway (like Spring Cloud Gateway or NGINX) to route traffic and distribute load across multiple instances of each service.
- **Database Scaling**: Implement Read Replicas for high-read services (like Task Service) and use connection pooling (HikariCP is already used).
- **Caching**: Introduce **Redis** to cache frequent read operations (e.g., User Profiles) to reduce database load.
