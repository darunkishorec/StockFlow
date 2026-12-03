# StockFlow

[![CI](https://github.com/darunkishorec/StockFlow/actions/workflows/ci.yml/badge.svg)](https://github.com/darunkishorec/StockFlow/actions/workflows/ci.yml)

A full-stack inventory management system built with Java Spring Boot and React. Manage products, suppliers, stock levels, and sales with real-time updates and low-stock alerts.

## Why StockFlow?

StockFlow demonstrates production-grade full-stack development practices:

- **Complete CRUD Operations**: Full create, read, update, delete functionality across all entities
- **Business Logic Validation**: Atomic sales transactions, referential integrity, stock threshold monitoring
- **RESTful API Design**: Proper HTTP semantics, status codes, and error handling
- **Security Implementation**: HTTP Basic Auth with Spring Security
- **Modern React Patterns**: Hooks, Context API, component composition
- **Professional UI/UX**: Clean design inspired by modern SaaS products (Linear, Vercel)
- **Database Relationships**: Proper JPA entity modeling with one-to-many and many-to-one relationships
- **Transaction Management**: ACID compliance for critical operations like sales
- **Type Safety**: DTOs for API contracts, Lombok for boilerplate reduction
- **Seed Data**: Automatic demo data initialization for easy testing

## Features

- **Product Management**: Track inventory with SKU, categories, pricing, and stock levels
- **Supplier Management**: Maintain supplier contacts and view linked products
- **Sales Tracking**: Record sales transactions with automatic stock reduction
- **Dashboard Analytics**: Real-time statistics including revenue, stock levels, and alerts
- **Low-Stock Alerts**: Automatic notifications when products fall below threshold
- **Stock Adjustments**: Add or reduce stock with audit trail
- **Search & Filter**: Quick product search and status-based filtering
- **Responsive Design**: Clean, professional UI optimized for desktop and mobile

## Screenshots

### Dashboard
![Dashboard](screenshots/dashboard.png)

### Products
![Products](screenshots/products-page.png)

### Suppliers
![Suppliers](screenshots/suppliers-page.png)

### Sales
![Sales](screenshots/sales-page.png)

## Tech Stack

### Backend
- **Java 17** - Core language
- **Spring Boot 3.2.5** - Application framework
- **Spring Data JPA** - Database ORM
- **Spring Security** - Authentication (HTTP Basic Auth)
- **MySQL 8** - Database
- **Maven** - Build tool
- **Lombok** - Boilerplate reduction

### Frontend
- **React 18** - UI framework
- **Vite** - Build tool and dev server
- **React Router** - Client-side routing
- **Axios** - HTTP client
- **React Icons** - Icon library

## Architecture

### System Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                         Client Layer                              │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │  React 18 (Vite)                                           │  │
│  │  - React Router for navigation                             │  │
│  │  - Axios for HTTP requests                                 │  │
│  │  - Context API for state management                        │  │
│  └────────────────────────────────────────────────────────────┘  │
└────────────────────────────────┬─────────────────────────────────┘
                                 │ HTTP/REST
                                 │ (Port 3000 → 8080 proxy)
┌────────────────────────────────▼─────────────────────────────────┐
│                       Application Layer                           │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │  Spring Boot 3.2.5                                         │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌─────────────────┐ │  │
│  │  │ Controllers  │→ │  Services    │→ │  Repositories   │ │  │
│  │  │ (REST API)   │  │ (Business    │  │  (JPA/Data      │ │  │
│  │  │              │  │  Logic)      │  │   Access)       │ │  │
│  │  └──────────────┘  └──────────────┘  └─────────────────┘ │  │
│  │                                                            │  │
│  │  Spring Security (HTTP Basic Auth)                        │  │
│  └────────────────────────────────────────────────────────────┘  │
└────────────────────────────────┬─────────────────────────────────┘
                                 │ JDBC
                                 │
┌────────────────────────────────▼─────────────────────────────────┐
│                        Persistence Layer                          │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │  MySQL 8                                                   │  │
│  │  - Products, Suppliers, Sales, Sale Items, Users          │  │
│  └────────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────┘
```

### Database Schema

```
┌─────────────────┐
│     Users       │
│─────────────────│
│ id (PK)         │
│ username        │
│ password        │
│ role            │
└─────────────────┘

┌─────────────────┐         ┌──────────────────┐
│   Suppliers     │         │    Products      │
│─────────────────│         │──────────────────│
│ id (PK)         │◄────────│ id (PK)          │
│ name            │  1    * │ name             │
│ contact_phone   │         │ sku              │
│ email           │         │ category         │
│ address         │         │ price            │
└─────────────────┘         │ stock_quantity   │
                            │ low_stock_thresh │
                            │ supplier_id (FK) │
                            └────────┬─────────┘
                                     │
                                     │ *
                                     │
                            ┌────────▼─────────┐
                            │   Sale Items     │
                            │──────────────────│
                            │ id (PK)          │
                      ┌─────│ sale_id (FK)     │
                      │  *  │ product_id (FK)  │
                      │     │ quantity         │
                      │     │ price_at_sale    │
                      │     └──────────────────┘
                      │
                      │ 1
            ┌─────────▼──────┐
            │     Sales      │
            │────────────────│
            │ id (PK)        │
            │ sale_date      │
            │ total_amount   │
            └────────────────┘
```

**Key Relationships:**
- One Supplier → Many Products
- One Product → Many Sale Items
- One Sale → Many Sale Items

## Getting Started

### Prerequisites

- **JDK 17** or higher
- **Maven 3.8+**
- **Node.js 16+** and npm
- **MySQL 8** running locally

### 1. Clone the Repository

```bash
git clone https://github.com/darunkishorec/StockFlow.git
cd StockFlow
```

### 2. Configure Database

Create a MySQL database and update credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/stockflow?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Start Backend

```bash
mvn spring-boot:run
```

The backend starts at `http://localhost:8080`. On first run, sample data (products, suppliers, sales) will be automatically seeded.

### 4. Start Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend starts at `http://localhost:3000`.

### 5. Login

Open `http://localhost:3000` and login with:

| Field    | Value      |
|----------|------------|
| Username | `owner`    |
| Password | `password` |

> **Note**: These are demo credentials for development only.

## Project Structure

```
src/main/java/com/stockflow/
├── controller/    # REST API endpoints
├── service/       # Business logic layer
├── repository/    # JPA data access
├── model/         # JPA entities
├── dto/           # Data transfer objects
├── security/      # Authentication configuration
├── config/        # App initialization & seed data
└── exception/     # Custom exception handling

frontend/src/
├── components/    # Reusable UI components
├── pages/         # Page-level components
├── services/      # API client (axios)
└── App.jsx        # Main app with routing
```

## Key Engineering Decisions

### Backend Architecture

1. **Three-Layer Architecture**: Controllers handle HTTP, Services contain business logic, Repositories manage data access
2. **DTO Pattern**: Separate request/response objects from entities to decouple API contracts from database schema
3. **Custom Exceptions**: Domain-specific exceptions (ResourceNotFoundException, InsufficientStockException) with proper HTTP status mapping
4. **Transactional Sales**: `@Transactional` ensures atomic multi-item sales - all items succeed or entire sale rolls back
5. **Eager vs Lazy Loading**: Suppliers fetch products eagerly for detail view, other endpoints use lazy loading for performance
6. **Seed Data on Boot**: `CommandLineRunner` initializes realistic demo data if database is empty

### Frontend Architecture

1. **Component Composition**: Reusable components (Button, Table, Modal) with variant props instead of multiple similar components
2. **Context for Global State**: Toast notifications and auth use React Context to avoid prop drilling
3. **Optimistic Rendering**: Show skeleton loaders immediately, then swap to real data for perceived performance
4. **Single API Client**: Centralized axios instance with interceptors for auth and error handling
5. **No State Management Library**: React's built-in hooks and Context API sufficient for this scale
6. **CSS Custom Properties**: Design tokens for colors, spacing, typography enable theme consistency

### Security Considerations

- HTTP Basic Auth for simplicity (suitable for demo/portfolio)
- Passwords hashed with BCrypt
- CORS configured for development (localhost:3000 → localhost:8080)
- **Production Note**: This uses demo credentials; real deployment needs JWT/OAuth2, HTTPS, environment-based configs

## API Documentation

All endpoints (except `/api/health` and `/api/auth/login`) require HTTP Basic Auth.

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List all products (supports `?search=` query) |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/low-stock` | List low-stock products |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |
| PUT | `/api/products/{id}/stock/add` | Add stock (`{"quantity": 10}`) |
| PUT | `/api/products/{id}/stock/reduce` | Reduce stock |

### Suppliers

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/suppliers` | List all suppliers |
| GET | `/api/suppliers/{id}` | Get supplier with linked products |
| POST | `/api/suppliers` | Create supplier |
| PUT | `/api/suppliers/{id}` | Update supplier |
| DELETE | `/api/suppliers/{id}` | Delete supplier (fails if products linked) |

### Sales

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/sales` | List all sales |
| POST | `/api/sales` | Record a sale (auto-reduces stock) |

### Dashboard

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard` | Get dashboard statistics |

### Auth & Health

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Validate credentials (no auth required) |
| GET | `/api/health` | Health check (no auth required) |

## Example API Requests

### Create a Supplier

```json
POST /api/suppliers
Content-Type: application/json
Authorization: Basic b3duZXI6cGFzc3dvcmQ=

{
  "name": "Fresh Foods Ltd",
  "contactPhone": "555-0100",
  "email": "orders@freshfoods.com",
  "address": "123 Market St, New York, NY 10001"
}
```

### Create a Product

```json
POST /api/products
Content-Type: application/json
Authorization: Basic b3duZXI6cGFzc3dvcmQ=

{
  "name": "Whole Milk 1L",
  "sku": "MILK-001",
  "category": "Dairy",
  "price": 60.00,
  "stockQuantity": 50,
  "lowStockThreshold": 15,
  "supplierId": 1
}
```

### Record a Sale

```json
POST /api/sales
Content-Type: application/json
Authorization: Basic b3duZXI6cGFzc3dvcmQ=

{
  "items": [
    { "productId": 1, "quantity": 2 },
    { "productId": 3, "quantity": 1 }
  ]
}
```

## Business Rules

- **Atomic Sales**: If any item has insufficient stock, the entire sale is rejected (409 Conflict)
- **Low-Stock Alert**: Products where `stockQuantity <= lowStockThreshold` are flagged
- **Price History**: Sale prices are captured at time of sale for historical accuracy
- **Referential Integrity**: Suppliers with linked products cannot be deleted

## Testing

A Postman collection is included at `StockFlow-Postman-Collection.json` with all API endpoints configured.

Run backend tests:
```bash
mvn test
```

API documentation (when backend is running):
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## License

This project is open source and available under the MIT License.

## Contact

Developed by [Darun Kishore C](https://github.com/darunkishorec)

---

**Note**: This is a portfolio/demonstration project with demo credentials. For production use, implement proper authentication, authorization, and security best practices.
