# Lab 4 – REST API Blueprints

Escuela Colombiana de Ingeniería Julio Garavito  
Software Architectures

---

## What this lab contains

This lab consists of building a web service to manage blueprints. Each blueprint has an author, a name, and a list of points representing coordinates. The base project delivers a version that works in memory, and the lab asks to add a real database, improve how the API responds, document the services, and add filters that process the blueprint points.

---

## Project structure and classes

![Architecture Diagram](architecture.png)

The project is organized in layers. Each layer has a clear responsibility and does not mix with the others. This allows changing one part without affecting the rest.

The **model layer** contains the classes that represent business data. A blueprint has an author, name, and points. A point is simply a two-dimensional coordinate implemented as a Java `record`.

The **persistence layer** is responsible for saving and retrieving data. It has an interface that defines the available operations and two implementations. The first saves data in computer memory and works for development or testing. The second saves data in PostgreSQL, a real database that keeps information even if the application shuts down.

The **services layer** contains the business logic. It decides what to do when someone requests a blueprint or when new points are added. It also applies the filters before returning results.

The **controllers layer** receives requests that arrive over the network and translates them into service calls. It then takes the response and sends it back in JSON format, always using the uniform `ApiResponse` structure.

The **filters layer** processes blueprint points. It can eliminate duplicate points or reduce the number of points to make blueprints simpler.

### Created classes

The `PostgresBlueprintPersistence` class was created to save data in a real database using Spring Data JPA. The `ApiResponse<T>` class was created so that all API responses have the same format with a code, a message, and the data. The `GlobalExceptionHandler` was created to capture any validation or server error and return an ordered response instead of a confusing stack trace.

### Modified classes

The main controller was modified to change the service route to `/api/v1/blueprints` and to use the `ApiResponse` class in all responses. The `IdentityFilter` received the `@Primary` annotation to be the default filter. The `pom.xml` was updated to include the necessary libraries for the database, metrics, and testing.

---

## Part 1 – Migration to PostgreSQL persistence

### What was requested

The original project saved blueprints in computer memory. If the application stopped, all information was lost. The lab asks to change this to use a PostgreSQL database that saves data permanently to disk.

### What was added

A new class was created that implements the same persistence interface but using a real database. This class uses object-relational mapping (ORM) to automatically convert Java objects into database records and vice versa. The database configuration was separated into an `application.yml` file with profiles that activate only when needed.

The `blueprint` table stores the author and the name. The `point` table stores the coordinates and has a foreign key pointing to the blueprint it belongs to. When saving a blueprint, all its points are saved automatically thanks to the cascade relationship.

The application is connected to PostgreSQL by activating the `postgres` Spring profile at startup. Without this profile, the application uses the in-memory implementation and no database is required.

---

## Part 2 – REST API best practices

### What was requested

The original API had some problems. The routes did not follow the recommended format. The response codes were not the most appropriate for each situation. And each response had a different format, which forced API consumers to understand many different cases.

### What was modified

The base route was changed to include the API version: `/api/v1/blueprints`. This is a best practice because if the service behavior needs to change in the future, a new version `/api/v2/...` can be launched without affecting those who use the previous version.

Each operation now returns the correct HTTP code. Successful queries return 200, new resources return 201, added points return 202, missing resources return 404, invalid data returns 400, and duplicates return 409.

All responses follow the same structure. They have a numeric `code`, a text `message`, and the requested `data`. This makes the client programmer's work easier because they only need to understand one structure, regardless of which endpoint was called.

---

## Part 3 – Documentation with OpenAPI / Swagger

### What was requested

Web services must be documented so that other people know how to use them. The lab asks to configure Swagger, a tool that automatically generates documentation from the source code.

### What was added

Each service has a brief description of what it does and the responses it can return, written using the `@Operation` and `@ApiResponse` annotations. Swagger reads this information and generates an interactive web page where all services can be seen, tested directly, and response examples viewed. The documentation is always in sync with the code because it is generated automatically from the annotations.

The Swagger UI is available at `http://localhost:8080/swagger-ui.html` when the application is running.

---

## Part 4 – Blueprint filters

### What was requested

Blueprints can have many points. The lab asks to implement filters that process those points to make blueprints cleaner or lighter.

### What was added

The **RedundancyFilter** eliminates duplicate points that appear consecutively. For example, if a blueprint has the points (1,1) (1,1) (2,2), the filter removes the second (1,1) because it is identical to the previous one. If the same point appears twice but not consecutively, both are kept.

The **UndersamplingFilter** reduces the number of points by half. It takes the points at even positions (indices 0, 2, 4, ...) and discards the rest. This is useful when you have many points and need a simpler version of the blueprint.

The **IdentityFilter** does not modify the blueprint. It is the default filter when no specific profile is activated.

Filters are activated using Spring profiles at startup. Profiles can also be combined, for example using PostgreSQL together with the redundancy filter at the same time.

---

## Part 5 – Automated tests

### What was added

Two types of tests were implemented.

**Unit tests** in `BlueprintsFilterTest` verify the filter logic in isolation without needing to start Spring. They test each filter with normal cases and with edge cases like empty lists or lists with very few points.

**Integration tests** in `BlueprintsAPIControllerTest` use `MockMvc` to simulate real HTTP requests to the endpoints. They verify that the response codes are correct, that the `ApiResponse` structure is present in all responses, and that error cases like non-existent resources or invalid data are handled correctly.

---

## Key concepts

### Uniform response with ApiResponse

All API responses have the same structure thanks to the `ApiResponse<T>` class. This class is a Java `record`, which means it is immutable and automatically generates all necessary methods. The generic type `T` allows reusing the same class to wrap any type of data, whether it is a single blueprint, a set of blueprints, or an error message.

### Spring Profiles

Profiles allow the same application to behave differently depending on the environment. For example, in development the in-memory persistence is used, and in production the database is used. When starting the application, the desired profile is chosen and Spring automatically loads the corresponding configurations. Profiles can be combined, for example activating `postgres` and `redundancy` at the same time.

### Object-relational mapping with JPA

A technique that allows working with relational databases using programming language objects. Instead of writing SQL queries manually, relationships between Java classes and database tables are defined with annotations like `@Entity`, `@OneToMany`, and `@ManyToOne`. The cascade relationship ensures that when saving a blueprint, all its points are automatically saved in the points table without any extra code.

### Swagger and OpenAPI

OpenAPI is a standard for describing REST APIs in a way readable by both machines and people. Swagger is the set of tools that implements that standard. This project uses `springdoc-openapi`, which reads the source code annotations and automatically generates the OpenAPI specification. It also generates an interactive web page where all endpoints, their expected parameters, and the responses they return can be explored.

### GlobalExceptionHandler

Centralizes the handling of all errors in a single place. Without it, each endpoint would have to separately capture validation and logic errors. With `@RestControllerAdvice`, Spring automatically intercepts exceptions and redirects them to the corresponding handler method. The result is always a properly structured `ApiResponse` with the correct HTTP code instead of a raw server error.

---

## Grading criteria

| Criterion | Weight |
|----------|------|
| API design (versioning, DTOs, ApiResponse) | 25% |
| Migration to PostgreSQL (repository and correct persistence) | 25% |
| Correct use of HTTP codes and error handling | 20% |
| Documentation with OpenAPI/Swagger + README | 15% |
| Basic tests (unit or integration) | 15% |

**Bonus:** Metrics with `spring-boot-starter-actuator` exposed at `/actuator/health` and `/actuator/metrics`.