# Spring Boot REST API

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen?logo=springboot)
![Docker](https://img.shields.io/badge/Docker-ready-blue?logo=docker)
![CI](https://img.shields.io/github/actions/workflow/status/AlexGamboaJr/spring-boot-rest-api/ci.yml?label=CI&logo=githubactions)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

REST API built with Spring Boot demonstrating production-ready practices: JWT authentication, JPA/PostgreSQL, unit and integration tests, Docker containerization, and GitHub Actions CI/CD.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2 |
| Persistence | Spring Data JPA + PostgreSQL |
| Security | Spring Security + JWT (JJWT 0.12) |
| Tests | JUnit 5 + Mockito + MockMvc |
| Container | Docker + Docker Compose |
| CI/CD | GitHub Actions |

---

## Arquitetura & SOLID

Este projeto aplica os 5 princípios SOLID:

| Princípio | Onde foi aplicado |
|---|---|
| **S** — Single Responsibility | Cada classe tem uma responsabilidade: `UserService` só gerencia usuários, `JwtUtil` só gerencia tokens, `JwtFilter` só filtra requisições |
| **O** — Open/Closed | `UserService` é uma interface — adicionar novo comportamento significa criar nova implementação, não alterar a existente |
| **L** — Liskov Substitution | `UserServiceImpl` pode ser substituída por qualquer outra implementação de `UserService` sem quebrar o sistema |
| **I** — Interface Segregation | Interfaces separadas para `UserService` e `ProductService` — nenhuma classe é forçada a implementar métodos que não usa |
| **D** — Dependency Inversion | Controllers dependem das interfaces (`UserService`, `ProductService`), não das implementações concretas (`UserServiceImpl`) — injeção via construtor |

### Design Patterns utilizados
- **Repository Pattern** — `UserRepository` e `ProductRepository` abstraem o acesso ao banco
- **DTO Pattern** — separação entre entidades JPA e objetos de transferência (records Java)
- **Filter Chain** — `JwtFilter` intercepta requisições sem acoplar a lógica de negócio

---

## Running Locally

### Prerequisites
- Java 21
- Maven 3.9+
- PostgreSQL 16 running on port 5432

### Steps

```bash
# Clone the repository
git clone https://github.com/AlexGamboaJr/spring-boot-rest-api.git
cd spring-boot-rest-api

# Create the database
psql -U postgres -c "CREATE DATABASE apidb;"

# Run the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

## Running with Docker

```bash
# Build and start all services (PostgreSQL + App)
docker-compose up --build

# Stop services
docker-compose down
```

The API will be available at `http://localhost:8080`.

---

## Running Tests

```bash
# Run all tests (uses H2 in-memory database — no external dependencies needed)
mvn test

# Run tests and generate coverage report
mvn test jacoco:report
```

---

## API Endpoints

### Auth

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/auth/register` | Public | Register a new user |
| POST | `/auth/login` | Public | Login and receive JWT token |

### Users

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/users` | Required | List all users |
| GET | `/users/{id}` | Required | Get user by ID |
| PUT | `/users/{id}` | Required | Update user |
| DELETE | `/users/{id}` | Required | Delete user |

### Products

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/products` | Public | List all active products |
| GET | `/products/{id}` | Public | Get product by ID |
| POST | `/products` | Required | Create product |
| PUT | `/products/{id}` | Required | Update product |
| DELETE | `/products/{id}` | Required | Soft-delete product |

---

## Example Requests

### Register
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Alex Gamboa","email":"alex@email.com","password":"senha123"}'
```

### Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alex@email.com","password":"senha123"}'
```

### Create Product (authenticated)
```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name":"Notebook","description":"Dell XPS","price":4999.99,"stock":10}'
```

---

## Project Structure

```
src/
├── main/java/com/alexgamboa/api/
│   ├── config/         # Security configuration
│   ├── controller/     # REST controllers
│   ├── dto/            # Request/Response records
│   ├── model/          # JPA entities
│   ├── repository/     # Spring Data repositories
│   ├── security/       # JWT utilities and filter
│   └── service/        # Business logic (interface + impl)
└── test/
    ├── controller/     # Integration tests with MockMvc
    └── service/        # Unit tests with Mockito
```

---

## Author

**Alex Gamboa Junior**
- GitHub: [github.com/AlexGamboaJr](https://github.com/AlexGamboaJr)
- LinkedIn: [linkedin.com/in/alexgamboajr](https://linkedin.com/in/alexgamboajr)
