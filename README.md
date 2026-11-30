# Vehicle Service Management – Completed Solution

Completed solution for COMP 301 Assignment 1. Built with Java 21, Spring Boot 4.2.0, Maven, Spring Web, Spring Data JPA, H2, and Spring `RestClient`.

**Student:** Can Lukas Türkoğlu (20222905045)

## Run locally (no Docker)
1. Start instructor `parts-inventory-service` at port 8081.
2. Run `mvn spring-boot:run` here (or start `VehicleServiceApplication`). Vehicle service listens on port 8080.
3. Health check: `GET http://localhost:8080/api/health`.
4. H2 console: `http://localhost:8080/h2-console`; JDBC URL `jdbc:h2:mem:vehiclesdb`, user `sa`, blank password.

## Architecture & Included Components
- `Customer`, `Vehicle`, `ServiceAppointment`, and `AppointmentItem` entities with JPA relationships
- Spring Data JPA repositories with JPQL and Named Query declarations
- Customer and vehicle registration/listing endpoints (`/api/customers`, `/api/customers/{id}/vehicles`)
- `RestClient` integration with `parts-inventory-service` (port 8081)

## Completed Implementation
- **Appointment Creation & Retrieval:** Implemented `POST /api/appointments` and `GET /api/appointments/{id}` endpoints along with `AppointmentService` business logic.
- **Remote Part Lookup & Stock Validation:** Integrated `RestClient` calls to verify part availability and fetch unit prices from `parts-inventory-service`.
- **Server-Side Pricing:** Calculated line-item unit prices and overall `estimatedTotal` on the server side.
- **Global Error Handling:** Configured `@RestControllerAdvice` (`GlobalExceptionHandler`) mapping `400 Bad Request`, `404 Not Found`, `409 Conflict` (insufficient stock), and `503 Service Unavailable`.
- **JSON-Safe Responses:** Structured DTOs and entity serialization annotations to prevent bidirectional recursion.
