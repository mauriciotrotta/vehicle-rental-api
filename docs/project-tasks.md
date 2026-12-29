# Project tasks

Task list for the project management board (Trello, GitHub Projects or similar). Each line is one card. Labels group the cards: `setup`, `model`, `security`, `api`, `testing`, `docs`, `presentation`, `bonus`.

## Backlog > Done

### Setup `setup`
- [x] Choose the project idea and write the proposal
- [x] Draw the class diagram and get the idea approved
- [x] Create the GitHub repository and the feature-branch workflow
- [x] Generate the Spring Boot project (Web, JPA, MySQL, Validation, Security)
- [x] Create the MySQL database and a dedicated app user

### Domain model `model`
- [x] Vehicle hierarchy with JOINED inheritance (Vehicle, Car, Motorbike, Van)
- [x] AppUser, Customer and Rental entities
- [x] Enums: Role, VehicleStatus, RentalStatus, Transmission
- [x] Repositories and relationships (Rental owns the foreign keys)

### Security `security`
- [x] JWT Bearer authentication with Spring Security resource server
- [x] Register and login endpoints
- [x] Role-based access (ADMIN and USER)
- [x] First admin account created from configuration
- [x] Ownership rules (a customer sees only their own data)

### API `api`
- [x] Vehicle CRUD with per-type validation
- [x] Customer profile routes
- [x] Rental routes: create, list, cancel, complete
- [x] Price calculation and overlapping-rental check
- [x] Global exception handler with consistent JSON errors
- [x] Input validation on every route

### Testing `testing`
- [x] Integration tests for auth, vehicles and rentals (H2)
- [x] Postman collection with tests for every route
- [ ] Run the full Postman collection against MySQL
- [ ] Manual smoke test of the final build

### Documentation `docs`
- [x] README with all required sections
- [x] Class diagram
- [x] Use case diagram
- [ ] Add the board link to the README

### Presentation `presentation`
- [ ] Draft the slides (title, about me, pitch, technical challenge, big mistake, demo, closing)
- [ ] Add the presentation file to the repository
- [ ] Rehearse the 5-minute talk and the demo

### Bonus `bonus`
- [ ] Spring AI chat endpoint with tool calling (needs an API key)

## Suggested board columns

`Backlog` > `To do` > `In progress` > `Review` > `Done`

Use one colour per label, and put the feature branch name in each card so the board matches the Git history.
