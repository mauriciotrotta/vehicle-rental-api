# Vehicle Rental API

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8%2B-blue)
![Auth](https://img.shields.io/badge/Auth-JWT%20Bearer-purple)

REST API for a vehicle rental company, built with Java 21 and Spring Boot. Administrators manage the fleet of cars, motorbikes and vans. Customers register, browse the fleet and book vehicles for a date range. The API calculates the price, rejects overlapping bookings and makes sure each customer can only see their own rentals.

## Description of the project

**What it does**

- **Fleet management (admin):** create, read, update and delete cars, motorbikes and vans.
- **Customer accounts:** self-registration creates a customer profile and returns a Bearer token. Customers can read and update only their own profile.
- **Rentals:** a customer rents a vehicle for a period. The total price is the daily rate multiplied by the number of days, counting both the first and the last day. Overlapping rentals of the same vehicle are rejected. The owner can cancel a rental, and an admin marks it as completed when the vehicle is returned.
- **Security:** every route except register and login needs a valid Bearer token. Two roles (`ADMIN` and `USER`) decide who can do what.

**Why I chose it.** A rental business needs all the pieces of a real backend in a small domain: inheritance (each vehicle type has different data), relationships, business rules (availability and pricing) and role-based security.

**Design decisions**

- **JOINED inheritance for vehicles.** A `Vehicle` has common columns (brand, plate, rate) and each type has its own (seats, engine size, cargo capacity). JOINED keeps one table per class with no empty columns and no duplicated data. SINGLE_TABLE would leave many NULL columns, and TABLE_PER_CLASS would repeat the common columns and make "all vehicles" queries harder.
- **`Rental` owns the foreign keys.** `Customer` and `Vehicle` do not hold a list of rentals, so there are no unneeded bidirectional relationships.
- **Stateless JWT.** Tokens are signed with HS256 using Spring Security's own resource server, so no extra JWT library is needed. The token carries the user's role.
- **DTOs for requests and responses.** Entities are never exposed directly, and passwords never leave the server (only a BCrypt hash is stored).

## Class Diagram

Simplified UML class diagram (also in [`docs/class-diagram.md`](docs/class-diagram.md)). A use case diagram is in [`docs/use-case-diagram.md`](docs/use-case-diagram.md).

```mermaid
classDiagram
    direction LR
    class AppUser {
        -Long id
        -String email
        -String passwordHash
        -Role role
    }
    class Customer {
        -Long id
        -String fullName
        -String phone
        -String driverLicense
    }
    class Vehicle {
        <<abstract>>
        -Long id
        -String brand
        -String model
        -int year
        -String plate
        -BigDecimal dailyRate
        -VehicleStatus status
    }
    class Car {
        -int seats
        -Transmission transmission
    }
    class Motorbike {
        -int engineCc
    }
    class Van {
        -int cargoCapacityKg
    }
    class Rental {
        -Long id
        -LocalDate startDate
        -LocalDate endDate
        -BigDecimal totalPrice
        -RentalStatus status
    }
    Vehicle <|-- Car
    Vehicle <|-- Motorbike
    Vehicle <|-- Van
    Customer "1" --> "1" AppUser : login account
    Rental "*" --> "1" Customer : rented by
    Rental "*" --> "1" Vehicle : rents
```

## Setup

**Requirements:** Java 21 and a MySQL 8+ server. Maven is included through the wrapper (`mvnw`).

1. **Create the database and a user** (use your own password):

   ```sql
   CREATE DATABASE vehicle_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'vehicle_app'@'localhost' IDENTIFIED BY 'choose-a-password';
   GRANT ALL PRIVILEGES ON vehicle_rental.* TO 'vehicle_app'@'localhost';
   ```

2. **Provide the settings.** Nothing secret is stored in the repository. Use environment variables, or create `src/main/resources/application-local.properties` (it is git-ignored):

   | Setting | Environment variable | Meaning |
   |---|---|---|
   | `spring.datasource.url` | `DB_URL` | JDBC URL, default `jdbc:mysql://localhost:3306/vehicle_rental` |
   | `spring.datasource.username` | `DB_USERNAME` | default `vehicle_app` |
   | `spring.datasource.password` | `DB_PASSWORD` | database password |
   | `app.jwt.secret` | `JWT_SECRET` | Base64 key of at least 32 bytes |
   | `app.admin.email` | `ADMIN_EMAIL` | email of the first admin |
   | `app.admin.password` | `ADMIN_PASSWORD` | password of the first admin. If empty, no admin is created |

   To generate a JWT secret in PowerShell:

   ```powershell
   $b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
   ```

3. **Run the application:**

   ```
   mvnw spring-boot:run
   ```

   Or, with an `application-local.properties` file: `mvnw spring-boot:run -Dspring-boot.run.profiles=local`. The tables are created automatically on the first start, and the first admin account is created if `ADMIN_PASSWORD` is set.

4. **Run the tests** (they use an in-memory H2 database and do not touch MySQL):

   ```
   mvnw test
   ```

> If the project folder path contains an apostrophe, the Maven wrapper fails on Windows. Run it from a path without special characters.

## Technologies Used

- Java 21
- Spring Boot 4 (Spring Web MVC)
- Spring Data JPA and Hibernate
- Spring Security with the OAuth2 resource server (JWT Bearer, HS256)
- MySQL (application) and H2 (tests only)
- Bean Validation (Jakarta Validation)
- JUnit 5 and MockMvc
- Maven
- Git and GitHub, with a feature-branch workflow and pull requests

## Controllers and Routes structure

Send the token on every request except register and login: `Authorization: Bearer <token>`.

| Controller | Method | Route | Access | Description |
|---|---|---|---|---|
| `AuthController` | POST | `/api/auth/register` | Public | Create a customer account and get a token |
| | POST | `/api/auth/login` | Public | Log in and get a token |
| `VehicleController` | GET | `/api/vehicles` | Any logged-in user | List vehicles, optional `?status=AVAILABLE` |
| | GET | `/api/vehicles/{id}` | Any logged-in user | Get one vehicle |
| | POST | `/api/vehicles` | ADMIN | Create a car, motorbike or van |
| | PUT | `/api/vehicles/{id}` | ADMIN | Update a vehicle |
| | DELETE | `/api/vehicles/{id}` | ADMIN | Delete a vehicle (not if it has rentals) |
| `CustomerController` | GET | `/api/customers` | ADMIN | List all customers |
| | GET | `/api/customers/me` | Logged-in customer | Own profile |
| | GET | `/api/customers/{id}` | Owner or ADMIN | Get a profile |
| | PUT | `/api/customers/{id}` | Owner or ADMIN | Update a profile |
| | DELETE | `/api/customers/{id}` | ADMIN | Delete a customer (not if they have rentals) |
| `RentalController` | GET | `/api/rentals` | Logged-in user | Admin: all rentals. Customer: own rentals |
| | GET | `/api/rentals/{id}` | Owner or ADMIN | Get a rental |
| | POST | `/api/rentals` | Logged-in customer | Rent a vehicle |
| | PATCH | `/api/rentals/{id}/cancel` | Owner or ADMIN | Cancel an active rental |
| | PATCH | `/api/rentals/{id}/complete` | ADMIN | Mark a rental as returned |

**Status codes:** `201` created, `204` deleted, `400` invalid input, `401` missing or invalid token, `403` not allowed, `404` not found, `409` conflict (duplicate plate or email, overlapping rental).

**Example**

```
POST /api/auth/register
{"email":"ana@example.com","password":"password123","fullName":"Ana Lopez","driverLicense":"LIC-001"}

POST /api/rentals          (Authorization: Bearer <token>)
{"vehicleId":1,"startDate":"2027-03-10","endDate":"2027-03-12"}
```

**Project structure**

```
src/main/java/com/ironhack/vehiclerental
  config/       startup data (first admin)
  controller/   REST controllers
  dto/          request and response objects, grouped by feature
  exception/    custom exceptions and the global error handler
  model/        JPA entities and enums
  repository/   Spring Data repositories
  security/     JWT creation, security rules and helpers
  service/      business logic
```

## Extra links

- Project management board: [GitHub Project "Vehicle Rental API"](https://github.com/users/mauriciotrotta/projects/1) (cards are labelled `setup`, `model`, `security`, `api`, `testing`, `docs`, `presentation` and `bonus`; the full list is also in [`docs/project-tasks.md`](docs/project-tasks.md))
- Presentation slides: [`docs/presentation`](docs/) _(add the file before the presentation)_
- Postman collection: [`docs/vehicle-rental.postman_collection.json`](docs/vehicle-rental.postman_collection.json)

## Future Work

- Mark a vehicle as `RENTED` automatically while it has an active rental.
- Search vehicles by availability for a date range.
- Pagination and sorting on the list routes.
- Payments and invoices for completed rentals.
- Spring AI chat endpoint with tool calling, so a user can ask "which vans are free next week?".
- Refresh tokens and a logout list for revoked tokens.

## Resources

- [Spring Security: OAuth 2.0 Resource Server (JWT)](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- [Spring Data JPA reference](https://docs.spring.io/spring-data/jpa/reference/)
- [Jakarta Persistence inheritance strategies](https://jakarta.ee/specifications/persistence/)
- Ironhack Backend bootcamp course material
- AI assistant used for pair programming and code review

## Team members

- Mauricio Trotta ([@mauriciotrotta](https://github.com/mauriciotrotta))
