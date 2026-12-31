# Orders Service — Layered Spring Boot Microservice

A small, complete Spring Boot service that demonstrates the layered
enterprise architecture I have worked with throughout my career in release
engineering, DevOps and full-stack roles: a clean Controller → Business →
Repository design, wired entirely with constructor dependency injection.
This is a selected, self-contained example of that kind of Spring work,
uploaded to GitHub in December 2026 so the design can be reviewed in code.

## The problem

Order handling in a growing system fails in predictable ways when everything
sits in one class: HTTP code mixed with business rules, business rules mixed
with database code, nothing testable without starting the whole application,
and error responses that leak stack traces. This service is the opposite
shape — each concern in its own layer, each layer replaceable, and the
business layer unit-tested in isolation.

## Architecture

```
Controller layer    OrderController            HTTP only: paths, @Valid, status codes
        |  constructor injection (OrderService interface)
Service layer       OrderServiceImpl           business rules; extends BaseService
                    BaseService (abstract)     shared logging + validation for all services
        |  constructor injection (interfaces)
Data layer          InMemoryOrderRepository    implements OrderRepository
Supporting          EmailNotificationService   implements NotificationService
Cross-cutting       GlobalExceptionHandler     @RestControllerAdvice: 400 / 404 JSON errors
                    AppConfig                  @Configuration + @Bean for non-scannable types
```

Key design points:

- **No layer skips a layer.** The controller never touches the repository;
  the service never touches HTTP.
- **Interfaces between layers.** Every dependency is an interface injected
  through a constructor — never created with `new`, never field-injected.
- **Parent/child classes.** `OrderServiceImpl extends BaseService`: shared
  validation and logging are written once in the abstract parent and used by
  the child. See `WALKTHROUGH.md` for the full explanation.
- **The pom is the build's design document.** Parent pom inheritance,
  centralised properties, `dependencyManagement`, starters, and dev/prod
  profiles — explained section by section in `POM-DESIGN.md`.

## Stack

- Java 17, Spring Boot 3.3.5 (Spring MVC, Bean Validation, Actuator)
- Maven (parent pom, dependency management, dev/prod profiles)
- JUnit 5 + Mockito for unit tests
- Bash for the deployment health-check script (`unix-demo/`)

## API

| Method | Path | Result |
|---|---|---|
| POST | `/api/orders` | 201 + created order (400 with field errors if validation fails) |
| GET | `/api/orders/{id}` | 200 + order (404 if it does not exist) |
| GET | `/api/orders` | 200 + all orders |
| DELETE | `/api/orders/{id}` | 204 (404 if it does not exist) |
| GET | `/actuator/health` | Actuator health status |

Example:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Asha Khan","product":"Keyboard","quantity":2,"unitPrice":49.99}'
```

## How to run

Requires Java 17 and Maven.

```bash
mvn spring-boot:run            # dev profile (default)
mvn spring-boot:run -Pprod     # prod profile

# or build the executable jar and run it
mvn clean package
java -jar target/orders-service-1.0.0.jar
```

Then run the deployment health check against it:

```bash
./unix-demo/health-check.sh http://localhost:8080
```

## Tests

```bash
mvn test
```

`OrderServiceImplTest` (JUnit 5 + Mockito) tests the business layer with no
Spring context, no HTTP and no database: the repository and notification
service are mocks, injected through the same constructor Spring uses in
production. It covers order creation (including the calculated total and the
notification call) and the not-found path.

## Project layout

```
pom.xml                       build design — see POM-DESIGN.md
POM-DESIGN.md                 the pom explained section by section
WALKTHROUGH.md                architecture, DI flow, interview Q&A
src/main/java/com/fariha/orders/
  OrdersApplication.java
  controller/OrderController.java
  service/OrderService.java, BaseService.java, OrderServiceImpl.java
  repository/OrderRepository.java, InMemoryOrderRepository.java
  model/Order.java, OrderRequest.java, OrderResponse.java
  notification/NotificationService.java, EmailNotificationService.java
  exception/GlobalExceptionHandler.java, OrderNotFoundException.java
  config/AppConfig.java
src/test/java/com/fariha/orders/service/OrderServiceImplTest.java
unix-demo/health-check.sh     post-deployment health check (Bash)
```

The patterns here — REST CRUD, `@Valid` validation, `@ControllerAdvice`
exception handling, Mockito service tests — follow the well-known
mkyong.com Spring Boot tutorial style, which matches the Spring work I have
done professionally.

## Deliberate simplifications

- The repository is in-memory by design: the `OrderRepository` interface is
  the seam where Spring Data JPA would plug in, with no change to the
  service or controller layers.
- The notification service logs the email it would send, so the project runs
  with no mail server configured.

## How AI tools were used, and what I verified

I use AI tools (including Muse) the way I have used code assistants
throughout my recent work: to draft boilerplate, generate the first pass of
repetitive code such as getters, DTO conversions and test scaffolding, and
to help draft documentation. AI output is a draft, not a deliverable.

What I personally verified in this project:

- **The layering and injection design** — every dependency is an interface,
  injected through a constructor; I checked each class against that rule.
- **The parent/child design** — `BaseService` holds the shared behaviour and
  `OrderServiceImpl` uses it; I reviewed the inheritance and the
  `getClass()`-based logger so log output names the child class.
- **The pom** — parent, properties, `dependencyManagement`, starters and
  profiles were reviewed section by section (see `POM-DESIGN.md`), because
  explaining the build design is part of the work.
- **The business rules and error paths** — validation rules on the request
  DTO, the 400/404 mapping in the global exception handler, and the
  not-found behaviour in the service.
- **The test expectations** — the totals, status values and mock
  verifications in `OrderServiceImplTest` were checked by hand against the
  service code.
- **The health-check script** — commands, exit codes and failure paths
  reviewed line by line.

I can explain every layer, every injection and every section of the pom in
this repository — that was the standard this example was built to.
