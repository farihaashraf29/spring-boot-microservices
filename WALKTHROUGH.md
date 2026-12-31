# Walkthrough — How This Service Is Built, and How to Explain It

Read this top to bottom once, and you can explain the whole project. Every
answer line below is short, truthful English you can say as-is.

---

## 1. Architecture

```
                        HTTP request (JSON)
                              |
                              v
  +-------------------------------------------------------------+
  |  CONTROLLER LAYER                                           |
  |  OrderController                                            |
  |  - knows HTTP only: paths, status codes, @Valid             |
  |  - depends on the OrderService INTERFACE                    |
  +------------------------------+------------------------------+
                                 |  constructor injection
                                 v
  +-------------------------------------------------------------+
  |  BUSINESS / SERVICE LAYER                                   |
  |  OrderService (interface)                                   |
  |  OrderServiceImpl (implements OrderService,                 |
  |                    extends BaseService)                     |
  |  - business rules, inherited validation + logging           |
  |  - depends on OrderRepository + NotificationService         |
  |    INTERFACES                                               |
  +--------------+---------------------------+------------------+
                 | constructor injection     | constructor injection
                 v                           v
  +----------------------------+   +---------------------------+
  |  DATA / REPOSITORY LAYER   |   |  NOTIFICATION             |
  |  OrderRepository (iface)   |   |  NotificationService      |
  |  InMemoryOrderRepository   |   |  EmailNotificationService |
  +----------------------------+   +---------------------------+

  Across all controllers:  GlobalExceptionHandler (@RestControllerAdvice)
  Beans Spring cannot scan: AppConfig (@Configuration + @Bean)
```

**The one rule:** each layer only talks to the layer directly below it, and
only through an interface. The controller never touches the repository. The
service never touches HTTP.

## 2. The dependency injection flow, in order

When the application starts, Spring does this — in this order:

1. **Component scan.** `@SpringBootApplication` scans `com.fariha.orders` and
   finds every `@RestController`, `@Service`, `@Repository` and
   `@Configuration` class.
2. **Leaves first.** Spring creates the beans that need nothing:
   `InMemoryOrderRepository` and `EmailNotificationService`.
3. **Service next.** Spring sees `OrderServiceImpl`'s constructor needs an
   `OrderRepository` and a `NotificationService`. It already has beans that
   match those interfaces, so it **passes them into the constructor**.
4. **Controller last.** `OrderController`'s constructor needs an
   `OrderService`. Spring passes the `OrderServiceImpl` bean in.
5. **@Bean methods.** Spring also calls `AppConfig.systemClock()` and stores
   the returned `Clock` as a bean, ready to inject anywhere.
6. **Requests flow.** A POST arrives → controller → service (business rules)
   → repository (save) → notification (email log) → response back up the
   same chain.

No class in this project creates its collaborator with `new`. Every class
**declares what it needs** and receives it. That is dependency injection.

## 3. How parent and child classes communicate

```
        BaseService            <- PARENT (abstract)
        - log (protected)
        - logAction()
        - requireNotBlank()
        - requirePositive()
             ^
             | extends
             |
        OrderServiceImpl       <- CHILD
        - createOrder() calls requireNotBlank() and logAction()
          as if they were its own methods
```

- `OrderServiceImpl extends BaseService`. The shared behaviour — logging in
  one format and basic validation — is written **once in the parent**.
- The child **calls the inherited protected methods** inside its own business
  methods. That call, child using parent behaviour, is the communication.
- `BaseService` is `abstract`: nobody creates a `BaseService` directly; it
  exists only to be extended.
- One subtle point worth saying: the parent's logger is created with
  `LoggerFactory.getLogger(getClass())`. `getClass()` returns the **child**
  class at runtime, so log lines say `OrderServiceImpl`, not `BaseService`.
  Same inherited code, behaviour decided by the actual child object — that is
  **polymorphism**.
- There is a second parent/child story in the build: `pom.xml` **inherits
  from the Spring Boot parent pom**, the same idea — child reuses what the
  parent provides and only adds what is specific to it.

## 4. One request, end to end (POST /api/orders)

1. JSON arrives. Spring converts it to an `OrderRequest` DTO.
2. `@Valid` runs the DTO rules (`@NotBlank`, `@Min`, `@DecimalMin`). If a rule
   fails, the service is never called — `GlobalExceptionHandler` returns 400
   with one message per bad field.
3. Controller calls `orderService.createOrder(request)` — one line.
4. Service re-checks the key rules using the **inherited** BaseService
   helpers, builds an `Order`, and sets status `CREATED`.
5. Service calls `orderRepository.save(order)` — the repository assigns the
   id and stores it.
6. Service calls `notificationService.notifyOrderCreated(saved)`.
7. Service converts the `Order` to an `OrderResponse` DTO (total calculated)
   and returns it. Controller wraps it in **201 Created**.

If step 4–6 asks for a missing order instead, the service throws
`OrderNotFoundException` and `GlobalExceptionHandler` turns it into a 404 —
the service itself knows nothing about HTTP codes.

---

## 5. Interview questions — with answer lines you can say as-is

**Q1. Why do you use constructor injection instead of field injection?**
> "With constructor injection, the object is complete as soon as it is
> created, the dependencies can be final, and I can test the class with mocks
> without starting Spring. With field injection I cannot do any of that
> cleanly."

*Roman Hindi note: Constructor injection matlab — class apni dependencies
khud nahi banati, bahar se constructor mein milti hain. Isi liye test mein
mock aasani se de sakte hain.*

**Q2. What are the layers in your service, and why separate them?**
> "Controller, service, and repository. The controller handles HTTP only, the
> service holds the business rules, and the repository handles data. Each
> layer depends only on the interface of the layer below it, so I can change
> one layer without changing the others."

*Roman Hindi note: Har layer ka ek hi kaam. Layer badlo, baaki layers ko
fark nahi padta, kyunki baat interface se hoti hai.*

**Q3. How do parent and child classes communicate in your project?**
> "My service implementation extends an abstract BaseService. The parent
> holds the shared logging and validation methods as protected, and the child
> calls those inherited methods inside its business logic. The parent is
> never created directly — it exists only to be extended."

*Roman Hindi note: Parent mein common kaam ek baar likha, child use inherit
karke istemal karta hai. Dobara likhne ki zaroorat nahi.*

**Q4. What is the difference between `dependencyManagement` and `dependencies` in the pom?**
> "dependencyManagement only fixes the version — it does not add the library.
> The dependencies section actually brings the library in. And because we
> inherit the Spring Boot parent pom, most versions are already managed for
> us."

*Roman Hindi note: dependencyManagement = rate list fix karna.
dependencies = asal mein library lena. Dono alag hain, ye sawal aksar
puchha jata hai.*

**Q5. How do you handle errors in your REST API?**
> "I use a global exception handler with @RestControllerAdvice. The service
> throws a business exception, like OrderNotFoundException, and the handler
> converts it into a proper HTTP response — 404 for not found, 400 with field
> errors for validation failures. The service itself never deals with HTTP
> status codes."

*Roman Hindi note: Error handling ek hi jagah — GlobalExceptionHandler.
Service sirf exception throw karta hai, HTTP code handler decide karta hai.*

**Q6. How did you test the service layer?**
> "With JUnit 5 and Mockito. I mock the repository and the notification
> service, and Mockito injects those mocks through the same constructor
> Spring uses in production. That is only possible because I used constructor
> injection — the test proves the design."

*Roman Hindi note: Test mein asli database nahi chalta — mock objects chalte
hain. Constructor injection hai isiliye mock andar de sakte hain.*

**Q7. Why do you use DTOs instead of returning your entity directly?**
> "The request DTO carries the validation rules, and the response DTO is the
> stable API shape. My internal model can change without breaking the API,
> and I can add calculated fields like the order total in the response."

*Roman Hindi note: DTO = bahar ki duniya ke liye alag shape. Andar ka model
badle to API nahi toot ti.*

**Q8. How do you check that a deployment is healthy?**
> "Spring Actuator exposes a health endpoint, and I have a shell script that
> checks it after deployment — it also calls a real API endpoint, checks disk
> space, and scans the recent log for errors, and it exits with a failure
> code if anything is wrong, so a pipeline can stop on it."

*Roman Hindi note: Deploy ke baad sirf "server up hai" kaafi nahi — script
asli API call, disk aur log teeno check karta hai.*

---

## 6. What is deliberately simple here (say this before they ask)

- The repository is **in-memory**. Swapping in Spring Data JPA means writing
  one new implementation of the same interface — no service or controller
  code changes. That swap being easy is the point of the design.
- The email service **logs** the email instead of sending it, so the project
  runs with no mail server. The interface is where a real mail sender plugs
  in.
