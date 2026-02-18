# Retail Order Management System

A RESTful API built with **Spring Boot** for managing retail orders, customers, products, and categories with full CRUD operations, order processing with stock management, and sales reporting.

## Tech Stack

- **Java 17** / **Spring Boot 3.2.2**
- **Spring Data JPA** (Hibernate)
- **MySQL** (runtime database)
- **Maven** (build tool)

## Project Structure

```
src/main/java/com/example/retailorder/
├── controller/          # REST API endpoints
│   ├── CategoryController
│   ├── CustomerController
│   ├── OrderController
│   ├── ProductController
│   └── ReportController
├── service/             # Business logic
│   ├── CategoryService
│   ├── CustomerService
│   ├── OrderService
│   ├── ProductService
│   └── ReportService
├── repository/          # Data access layer (JPA)
│   ├── CategoryRepository
│   ├── CustomerRepository
│   ├── OrderRepository
│   ├── OrderItemRepository
│   └── ProductRepository
├── model/               # JPA entities
│   ├── Category
│   ├── Customer
│   ├── Order
│   ├── OrderItem
│   └── Product
├── dto/                 # Data transfer objects
│   ├── OrderRequestDto
│   ├── OrderItemRequestDto
│   ├── SalesReportDto
│   ├── TopProductDto
│   ├── CategoryRevenueDto
│   └── CustomerPurchaseDto
├── exception/           # Custom exception handling
│   ├── GlobalExceptionHandler
│   ├── ResourceNotFoundException
│   ├── DuplicateResourceException
│   └── InsufficientStockException
└── RetailOrderApplication.java
```

## Prerequisites

- **Java 17** or higher
- **Maven 3.8+**
- **MySQL 8.0+**

## Setup & Run

### 1. Create the MySQL Database

```sql
CREATE DATABASE retail_order_db;
```

### 2. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/retail_order_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=1234
```

### 3. Build & Run

```bash
./mvnw spring-boot:run
```

The API will start at **http://localhost:1234**

## API Endpoints

### Categories
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/categories` | Get all categories |
| GET | `/api/categories/{id}` | Get category by ID |
| POST | `/api/categories` | Create a new category |
| PUT | `/api/categories/{id}` | Update a category |
| DELETE | `/api/categories/{id}` | Delete a category |

### Products
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/products` | Create a new product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |

### Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customers` | Get all customers |
| GET | `/api/customers/{id}` | Get customer by ID |
| POST | `/api/customers` | Create a new customer |
| PUT | `/api/customers/{id}` | Update a customer |
| DELETE | `/api/customers/{id}` | Delete a customer |

### Orders
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/orders` | Get all orders |
| GET | `/api/orders/{id}` | Get order by ID |
| POST | `/api/orders` | Place a new order |
| PUT | `/api/orders/{id}/status` | Update order status |

### Reports
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/sales-summary` | Get sales summary report |
| GET | `/api/reports/top-products` | Get top selling products |
| GET | `/api/reports/category-revenue` | Revenue by category |
| GET | `/api/reports/top-customers` | Top customers by purchase |

## Features

- **CRUD Operations** — Full create, read, update, delete for categories, products, customers, and orders
- **Order Processing** — Automatic stock validation and deduction when placing orders
- **Sales Reporting** — Aggregated reports for revenue, top products, and customer analytics
- **Exception Handling** — Global exception handler with custom exceptions for duplicate resources, insufficient stock, and not-found resources
- **Layered Architecture** — Clean separation of concerns with Controller → Service → Repository pattern
