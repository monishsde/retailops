# RetailOps – Retail Operations Management System

A backend application built using Java and Spring Boot to manage retail products, customers, inventory, and orders.

The project focuses on practical backend engineering concepts such as REST API development, database management, authentication, validation, transaction management, concurrency control, and caching.

## Tech Stack

- **Language:** Java
- **Framework:** Spring Boot
- **Database:** MySQL 8
- **ORM:** Spring Data JPA / Hibernate
- **Security:** Spring Security, JWT
- **Authentication:** BCrypt Password Encoding
- **Caching:** Redis
- **Build Tool:** Maven
- **API Testing:** Postman
- **Containerization:** Docker
- **IDE:** IntelliJ IDEA
- **Version Control:** Git and GitHub

## Implemented Features

### 1. Product Management

- Create, retrieve, update, and delete products.
- Unique SKU validation.
- Search products by name and SKU.
- Pagination, sorting, and filtering.
- Request validation and centralized exception handling.
- DTO-based request and response handling.
- Soft delete to preserve product records referenced by historical orders.

### 2. Customer Management

- Customer registration.
- Retrieve, update, and delete customer details.
- Email uniqueness validation.
- Password hashing using BCrypt.
- Passwords are never returned in API responses.

### 3. Authentication and Authorization

- Customer login using email and password.
- JWT-based authentication.
- Stateless session management.
- Role-based access control for CUSTOMER and ADMIN.
- Protected REST API endpoints.

### 4. Inventory Management

- Retrieve product inventory.
- Add stock and reduce stock.
- Validate stock quantities.
- Prevent stock reduction beyond available inventory.
- Handle insufficient stock with HTTP 409 Conflict.
- Pessimistic database locking to handle concurrent stock updates and prevent overselling.
- Prevent inventory operations on inactive products.

### 5. Order Management

- Place orders containing multiple products.
- Automatically calculate order totals.
- Store product price snapshots in order items.
- Automatically reduce inventory during order placement.
- Retrieve individual orders and customer-specific order history.
- Cancel pending orders.
- Restore product inventory when an order is cancelled.
- Validate order ownership and cancellation eligibility.
- Transactional order processing to maintain data consistency.

### 6. Redis Caching

- Cache frequently accessed product details using Redis.
- Configure cache expiration with a 10-minute TTL.
- Evict product cache entries when product details are updated or deleted.
- Evict cached product data after inventory changes.
- Invalidate product cache after order placement and cancellation.
- Prevent stale inventory data from being served through the cache.

### 7. Exception Handling

- Centralized exception handling using `@RestControllerAdvice`.
- Custom exceptions for product, customer, inventory, and order operations.
- Consistent API error responses.
- Appropriate HTTP status codes.

## Key Backend Concepts Practiced

- Layered architecture (Controller, Service, Repository).
- Dependency injection and constructor-based injection.
- REST API design.
- JPA entities and repositories.
- DTOs and Bean Validation.
- Spring Security filter chain.
- JWT authentication and authorization.
- BCrypt password hashing.
- Database transactions using `@Transactional`.
- Pessimistic locking and concurrency control.
- Soft delete implementation.
- Redis caching and cache invalidation.
- Entity relationships and cascading operations.
- Transactional inventory management.

## Project Architecture

The application follows a layered architecture:

- **Controller Layer:** Handles HTTP requests and responses.
- **Service Layer:** Contains business logic and transaction management.
- **Repository Layer:** Handles database operations using Spring Data JPA.
- **Entity Layer:** Represents database entities.
- **DTO Layer:** Handles API request and response data.
- **Security Layer:** Manages JWT authentication and role-based authorization.
- **Configuration Layer:** Contains application and Redis configuration.

## Planned Features

- Kafka-based asynchronous order event processing.
- AI-powered retail insights and demand forecasting.
- Additional unit and integration testing.
- Docker-based application deployment.
- Cloud deployment and production configuration.

## Getting Started

### Prerequisites

- Java 25 or compatible JDK.
- Maven.
- MySQL 8 or later.
- Redis 7 or later.
- Docker Desktop.
- IntelliJ IDEA or another Java IDE.

### Database Setup

Create a MySQL database:

```sql
CREATE DATABASE retailops_db;
```

### Redis Setup

Start a Redis container using Docker:

```bash
docker run --name retailops-redis -p 6379:6379 -d redis:7
```

Verify the Redis connection:

```bash
docker exec -it retailops-redis redis-cli ping
```

Expected output:

```text
PONG
```

### Environment Variables

Configure the following environment variables before starting the application:

```text
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_base64_encoded_secret
```

Keep actual credentials outside source control.

### Run the Application

```bash
mvn spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## API Base Path

```text
/api/v1
```

## Main API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/products` | Create product |
| GET | `/api/v1/products` | Get products |
| GET | `/api/v1/products/{id}` | Get product by ID |
| PUT | `/api/v1/products/{id}` | Update product |
| DELETE | `/api/v1/products/{id}` | Soft-delete product |
| GET | `/api/v1/products/search` | Search products by name |
| GET | `/api/v1/products/search/sku` | Search products by SKU |
| POST | `/api/v1/auth/register` | Register customer |
| POST | `/api/v1/auth/login` | Login |
| GET | `/api/v1/customers` | Get customers |
| GET | `/api/v1/products/{id}/inventory` | Get inventory |
| PATCH | `/api/v1/products/{id}/inventory/add` | Add stock |
| PATCH | `/api/v1/products/{id}/inventory/reduce` | Reduce stock |
| POST | `/api/v1/orders` | Place an order |
| GET | `/api/v1/orders/{id}` | Get order by ID |
| GET | `/api/v1/orders/my` | Get logged-in customer's orders |
| PATCH | `/api/v1/orders/{id}/cancel` | Cancel a pending order |

Most endpoints require authentication and appropriate roles.

## Project Status

**Completed:**
- Product Management
- Customer Management
- JWT Authentication and Authorization
- Inventory Management
- Concurrency Control
- Order Management
- Redis Product Caching
- Cache Invalidation

**Upcoming:**
- Kafka-based asynchronous processing
- AI-powered retail insights
- Additional automated testing
- Deployment

---

*RetailOps is being developed incrementally, with an emphasis on understanding core backend engineering concepts and building a practical, interview-ready application.*