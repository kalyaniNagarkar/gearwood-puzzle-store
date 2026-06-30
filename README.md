# Gearwood Puzzle Store

A full-stack e-commerce web application for an online wooden puzzle retailer, built with Spring Boot MVC. Supports both customer-facing shopping functionality and administrator-only product management, with role-based access control enforced at both the UI and controller levels.

Built for SE 352/452 — Object-Oriented Enterprise Computing · DePaul University, Chicago · 2026.

## Tech Stack

- **Java · Spring Boot** — application framework
- **Spring MVC** — layered MVC architecture (Controllers → Services → Repositories → Entities)
- **Spring Security** — authentication, authorization, role-based access control (CUSTOMER / ADMIN)
- **Spring Data JPA · Hibernate** — ORM and data persistence
- **Thymeleaf** — server-side templating
- **H2** — in-memory database (development)
- **Maven** — build and dependency management

## Features

**Customer:**
- Browse and search product catalog with filtering (keyword, category, difficulty, price range)
- View product details with multiple image support and thumbnail switching
- Register and authenticate accounts (Spring Security)
- Manage shopping cart (persists across requests, clears on successful checkout)
- Complete checkout with shipping and payment information
- Tax calculation (8.25%) and free shipping on orders $75+
- View order history and detailed order receipts

**Administrator:**
- Create and edit products
- Activate / deactivate products (inactive products hidden from customers)
- Safe product deletion — products associated with existing orders or carts are deactivated rather than deleted
- Role-based UI — admin controls appear contextually within standard product pages

**Security:**
- Authorization enforced at both UI and controller/server level
- Users can only access their own orders and account information
- Inactive product URLs blocked for non-admin users

## Architecture

```
src/main/java/com/example/puzzlestore/
  controller/     # Spring MVC controllers (Home, Product, Cart, Checkout, Account, Admin, Auth)
  service/        # Business logic (Product, Cart, Checkout, Order, User, Image)
  repository/     # Spring Data JPA repositories
  entity/         # JPA entities (Product, Manufacturer, User, Role, Order, OrderItem, CartItem)
  dto/            # Form objects (CheckoutForm, ProductForm, RegistrationForm)
  payment/        # Payment processor abstraction (PaymentProcessor interface + DummyPaymentProcessor)
  config/         # Spring Security config, MVC config, DataInitializer

src/main/resources/
  templates/      # Thymeleaf HTML templates
  static/         # CSS and product images
  application.properties
```

## Running Locally

### Prerequisites
- Java 17+
- Maven

### Run

```bash
cd gearwood
mvn spring-boot:run
```

Application starts at `http://localhost:8080`

H2 console available at `http://localhost:8080/h2-console` (dev only)

### Seeded Accounts

| Email | Password | Role |
|-------|----------|------|
| admin.user@gmail.com | (set in DataInitializer) | ADMIN |

## Notes

This project uses H2 in-memory database for development. Data is seeded on startup via `DataInitializer.java` and resets on each restart — this was a known tradeoff during development (the production target was MySQL). All application logic, architecture, and implementation is otherwise complete and functional.
