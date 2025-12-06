# CabConnect - Ride-Sharing Backend Platform

<div align="center">

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.0-brightgreen?style=for-the-badge&logo=springboot)
![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green?style=for-the-badge&logo=mongodb)
![JWT](https://img.shields.io/badge/JWT-Authentication-blue?style=for-the-badge&logo=jsonwebtokens)

**A robust, scalable backend API for modern ride-sharing applications**

[Features](#-features) · [Architecture](#-architecture) · [API Reference](#-api-reference) · [Getting Started](#-getting-started)

</div>

---

## Overview

CabConnect is a comprehensive backend solution powering ride-sharing services. Built with Spring Boot and MongoDB, it provides secure authentication, real-time trip management, dynamic fare calculation, and a rating system for quality assurance.

---

## Features

### Identity & Security
| Feature | Description |
|---------|-------------|
| **Account Registration** | Support for RIDER, DRIVER, and ADMIN roles |
| **Secure Authentication** | BCrypt password encryption with JWT tokens |
| **Role-Based Access** | Endpoint protection based on user roles |

### Trip Management
| Feature | Description |
|---------|-------------|
| **Booking System** | Create trips with origin/destination coordinates |
| **Driver Matching** | View and accept available trip requests |
| **Trip Lifecycle** | Full status tracking (Pending → Confirmed → In Progress → Finished) |
| **Cancellation** | Flexible trip cancellation for riders and drivers |

### Smart Features
| Feature | Description |
|---------|-------------|
| **Fare Calculation** | Dynamic pricing based on distance and vehicle category |
| **Distance Calculation** | Haversine formula for accurate GPS-based distances |
| **Rating System** | Bi-directional ratings with average calculation |
| **Driver Profiles** | Track earnings, completed trips, and ratings |

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        CabConnect API                           │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐           │
│  │   Identity   │  │   Booking    │  │    Rating    │           │
│  │  Controller  │  │  Controller  │  │  Controller  │           │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘           │
│         │                 │                 │                   │
│  ┌──────▼───────┐  ┌──────▼───────┐  ┌──────▼───────┐           │
│  │   Identity   │  │   Booking    │  │    Rating    │           │
│  │   Service    │  │   Service    │  │   Service    │           │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘           │
│         │                 │                 │                   │
│         │          ┌──────▼───────┐         │                   │
│         │          │     Fare     │         │                   │
│         │          │  Calculator  │         │                   │
│         │          └──────┬───────┘         │                   │
│         │                 │                 │                   │
│  ┌──────▼─────────────────▼─────────────────▼────────┐          │
│  │                  Repositories                     │          │
│  │  UserAccount │ BookingTrip │ DriverProfile │ ...  │          │
│  └──────────────────────┬────────────────────────────┘          │
│                         │                                       │
│  ┌──────────────────────▼─────────────────────────────┐         │
│  │                    MongoDB                         │         │
│  └────────────────────────────────────────────────────┘         │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### Project Structure

```
src/main/java/com/abdur/uber/
├── CabConnectApplication.java      # Application entry point
├── controller/
│   ├── IdentityController.java     # Authentication endpoints
│   ├── BookingController.java      # Trip management endpoints
│   └── RatingController.java       # Rating endpoints
├── service/
│   ├── IdentityService.java        # Auth business logic
│   ├── BookingService.java         # Trip business logic
│   ├── RatingService.java          # Rating business logic
│   ├── FareCalculatorService.java  # Pricing calculations
│   └── AccountDetailsService.java  # User details for security
├── entity/
│   ├── UserAccount.java            # User data model
│   ├── BookingTrip.java            # Trip data model
│   ├── DriverProfile.java          # Driver statistics
│   ├── Vehicle.java                # Vehicle information
│   └── TripRating.java             # Rating data model
├── repository/                      # MongoDB repositories
├── security/
│   ├── TokenProvider.java          # JWT generation/validation
│   ├── BearerTokenFilter.java      # Request authentication
│   └── WebSecurityConfiguration.java
├── enums/
│   ├── TripStatus.java             # PENDING, CONFIRMED, IN_PROGRESS, FINISHED, CANCELLED
│   ├── AccountRole.java            # RIDER, DRIVER, ADMIN
│   └── VehicleCategory.java        # ECONOMY, COMFORT, PREMIUM, XL, BIKE
├── exception/                       # Custom exceptions & handlers
└── payload/                         # Request/Response DTOs
```

---

## API Reference

### Authentication

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `POST` | `/api/identity/register` | Create new account | No |
| `POST` | `/api/identity/authenticate` | Login & get token | No |

### Trip Management

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `POST` | `/api/trips/book` | Create a trip booking | RIDER |
| `GET` | `/api/trips/available` | View pending trips | DRIVER |
| `POST` | `/api/trips/{id}/accept` | Accept a trip | DRIVER |
| `POST` | `/api/trips/{id}/start` | Start the trip | DRIVER |
| `POST` | `/api/trips/{id}/complete` | Complete the trip | DRIVER |
| `POST` | `/api/trips/{id}/cancel` | Cancel a trip | RIDER/DRIVER |
| `GET` | `/api/trips/rider/history` | Get rider's trips | RIDER |
| `GET` | `/api/trips/driver/history` | Get driver's trips | DRIVER |

### Ratings

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `POST` | `/api/ratings/submit` | Submit a rating | Yes |
| `GET` | `/api/ratings/account/{id}` | Get ratings for account | Yes |
| `GET` | `/api/ratings/account/{id}/average` | Get average rating | Yes |

---

## Vehicle Categories & Pricing

| Category | Base Fare | Per KM | Best For |
|----------|-----------|--------|----------|
| BIKE | $1.50 | $0.80 | Quick solo trips |
| ECONOMY | $2.50 | $1.20 | Budget-friendly |
| COMFORT | $4.00 | $1.80 | Extra legroom |
| XL | $5.00 | $2.00 | Groups (5+ seats) |
| PREMIUM | $6.50 | $2.50 | Luxury experience |

> **Note:** A $1.00 booking fee applies to all trips. Minimum fare is $5.00.

---

## Getting Started

### Prerequisites

- Java 21+
- MongoDB 7.0+
- Maven 3.9+

### Installation

```bash
# Clone the repository
git clone <repository-url>
cd uber-backend-assignment

# Start MongoDB
mongod --fork --logpath /var/log/mongodb.log --dbpath /data/db

# Run the application
./mvnw spring-boot:run
```

### Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.application.name=cabconnect
spring.data.mongodb.uri=mongodb://localhost:27017/cabconnect

# Security Configuration
cabconnect.security.signing-key=<your-256-bit-secret-key>
cabconnect.security.token-validity-ms=86400000
```

---

## Example Usage

### Register a Rider

```bash
curl -X POST http://localhost:8080/api/identity/register \
  -H "Content-Type: application/json" \
  -d '{
    "emailAddress": "rider@example.com",
    "password": "securepass123",
    "fullName": "John Rider",
    "phoneNumber": "1234567890",
    "accountRole": "RIDER"
  }'
```

### Book a Trip

```bash
curl -X POST http://localhost:8080/api/trips/book \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "originAddress": "123 Main Street",
    "originLatitude": 40.7128,
    "originLongitude": -74.0060,
    "destinationAddress": "456 Park Avenue",
    "destinationLatitude": 40.7589,
    "destinationLongitude": -73.9851,
    "preferredCategory": "ECONOMY"
  }'
```

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Runtime** | Java 21 |
| **Framework** | Spring Boot 3.4.0 |
| **Security** | Spring Security + JWT |
| **Database** | MongoDB |
| **Build Tool** | Maven |
| **Code Generation** | Lombok |

---

<div align="center">

**Built with Spring Boot**

</div>
