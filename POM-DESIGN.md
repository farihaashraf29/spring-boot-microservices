# POM Design — Reading `pom.xml` Like a Design Document

`pom.xml` stands for **Project Object Model**. It is Maven's build file, and
it is fair to call it the project's design document for the build: before a
single line of Java runs, this file decides the Java version, the framework
version, every library, how the jar is packaged, and how environments
differ. If you can explain this file, you can explain how the project is put
together.

Here is this project's `pom.xml`, section by section, in simple language.

---

## 1. Parent — "We inherit Spring Boot's decisions"

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.5</version>
</parent>
```

This project has a parent, just like a child class has a parent class. The
Spring Boot parent gives us **tested, compatible versions** of hundreds of
libraries and sensible build defaults. We inherit all of that. This is why
our own dependencies below do not need version numbers — the parent already
decided them, so Spring, Jackson and JUnit can never clash with each other.

**Say it like this:** *"The parent pom manages all the versions centrally, so
every library version is compatible and I never hard-code versions in each
module."*

## 2. Project identity — the GAV coordinates

```xml
<groupId>com.fariha</groupId>
<artifactId>orders-service</artifactId>
<version>1.0.0</version>
```

Three values identify any Maven artifact in the world: **G**roupId (who owns
it), **A**rtifactId (what it is), **V**ersion (which release). Together they
are the address Maven uses to find or publish the jar.

## 3. Properties — "Change it in one place"

```xml
<properties>
    <java.version>17</java.version>
    <mockito.version>5.11.0</mockito.version>
</properties>
```

Variables for the build. Java 17 is set here once. Any other part of the file
can use `${java.version}` instead of repeating `17`. One change here upgrades
the whole project.

## 4. dependencyManagement — "The rule book, not the shopping list"

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
        ...
    </dependencies>
</dependencyManagement>
```

This section **declares** versions and rules but does **not** add any library
by itself. It says: *"IF a module uses Mockito, THEN it must use this
version, and only for tests."* In a multi-module enterprise project, the
parent pom holds this section and every child module follows it — that is how
ten services stay on the same versions.

**Say it like this:** *"`dependencyManagement` only fixes the version; the
`dependencies` section is what actually brings the library in."* — this
distinction is a common interview question.

## 5. Dependencies — "What this service actually uses"

| Dependency | What it gives us | Used by |
|---|---|---|
| `spring-boot-starter-web` | Embedded Tomcat + Spring MVC | Controller layer |
| `spring-boot-starter-validation` | `@NotBlank`, `@Min`, `@Valid` | OrderRequest DTO |
| `spring-boot-starter-actuator` | `/actuator/health`, `/actuator/info` | Operations + `health-check.sh` |
| `spring-boot-starter-test` | JUnit 5 + Mockito (test scope only) | OrderServiceImplTest |

A **starter** is a bundle: one line brings a whole tested set of libraries for
one job. **Test scope** means the library is used to compile and run tests but
is never packaged into the runnable jar — production stays lean.

## 6. Build — "How the jar is produced"

```xml
<plugin>
    <artifactId>spring-boot-maven-plugin</artifactId>
</plugin>
```

This plugin repackages the build into one executable jar with the embedded
Tomcat inside it. Deployment becomes a single command:
`java -jar orders-service-1.0.0.jar` — no separate application server to
install.

## 7. Profiles — "Same code, different environment"

```xml
<profiles>
    <profile><id>dev</id> ... activeByDefault ...</profile>
    <profile><id>prod</id> ...</profile>
</profiles>
```

Profiles switch settings without changing code. `mvn spring-boot:run -Pdev`
activates the `dev` profile, so Spring loads `application-dev.properties`
(verbose logging). `-Pprod` loads `application-prod.properties` (quiet
logging). Same jar, different behaviour per environment — this is the pattern
used in real deployments.

---

## The 30-second summary (for interviews)

> "The pom inherits from the Spring Boot parent, so all library versions are
> managed centrally and stay compatible. Properties hold the versions in one
> place, dependencyManagement fixes versions without adding libraries, the
> dependencies section brings in the web, validation and actuator starters,
> the Spring Boot plugin packages one executable jar, and Maven profiles
> switch dev and prod settings without any code change."
