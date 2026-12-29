# Class Diagram

Simplified UML class diagram of the domain model. `Vehicle` is the parent of the JOINED inheritance hierarchy. `Rental` owns the foreign keys to `Customer` and `Vehicle`, so those two classes do not keep a list of rentals.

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
    class Role {
        <<enumeration>>
        ADMIN
        USER
    }
    class VehicleStatus {
        <<enumeration>>
        AVAILABLE
        RENTED
        MAINTENANCE
    }
    class RentalStatus {
        <<enumeration>>
        ACTIVE
        COMPLETED
        CANCELLED
    }
    class Transmission {
        <<enumeration>>
        MANUAL
        AUTOMATIC
    }

    Vehicle <|-- Car
    Vehicle <|-- Motorbike
    Vehicle <|-- Van
    Customer "1" --> "1" AppUser : login account
    Rental "*" --> "1" Customer : rented by
    Rental "*" --> "1" Vehicle : rents
    AppUser --> Role
    Vehicle --> VehicleStatus
    Rental --> RentalStatus
    Car --> Transmission
```
