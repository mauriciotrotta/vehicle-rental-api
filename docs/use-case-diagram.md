# Use Case Diagram

Two actors use the system. A **Customer** registers, browses the fleet and manages their own rentals. An **Admin** manages the fleet and has access to every customer and rental.

```mermaid
flowchart LR
    customer(["Customer (role USER)"])
    admin(["Admin (role ADMIN)"])

    subgraph system ["Vehicle Rental API"]
        register["Register an account"]
        login["Log in and get a Bearer token"]
        browse["Browse vehicles"]
        rent["Rent a vehicle"]
        myrentals["View and cancel own rentals"]
        profile["View and update own profile"]
        fleet["Create, update and delete vehicles"]
        allrentals["View all rentals and complete them"]
        customers["List, view and delete customers"]
    end

    customer --> register
    customer --> login
    customer --> browse
    customer --> rent
    customer --> myrentals
    customer --> profile

    admin --> login
    admin --> browse
    admin --> fleet
    admin --> allrentals
    admin --> customers
```
