# SpringBoot4Demo

A minimal Spring Boot 4 (Milestone) demo showcasing:
- Simple REST controller with API version header handling
- Migration from RestTemplate to the new Spring `RestClient`
- Basic integration tests

> Uses Java 21 and Spring Boot `4.0.0-M2` as configured in `build.gradle`.

## Table of Contents
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Project Structure](#project-structure)
- [Build & Run](#build--run)
- [Endpoint](#endpoint)
- [API Versioning](#api-versioning)
- [Using RestClient](#using-restclient)
- [Asserting HTTP Status in Tests](#asserting-http-status-in-tests)
- [Migrating from RestTemplate](#migrating-from-resttemplate)
- [Common Gradle Commands](#common-gradle-commands)
- [Next Ideas](#next-ideas)

## Prerequisites
- JDK 21 (Gradle Toolchain will download if missing)
- macOS / Linux / Windows shell
- (Optional) cURL or HTTP client (e.g. HTTPie, Postman)

## Quick Start
```bash
./gradlew clean test
./gradlew bootRun
```
Then call:
```bash
curl -i -H "X-API-VERSION: 1.0.0" http://localhost:8080/hello
curl -i -H "X-API-VERSION: 2.0.0" http://localhost:8080/hello
```

## Project Structure
```
src/
  main/java/com/example/demo/
    DemoApplication.java
    HelloController.java
  test/java/com/example/demo/
    HelloControllerTest.java
build.gradle
README.md
```

## Build & Run
Run tests:
```bash
./gradlew test
```
Run the application:
```bash
./gradlew bootRun
```
Create an executable JAR:
```bash
./gradlew bootJar
java -jar build/libs/*.jar
```

## Endpoint
| Method | Path    | Headers                | Description                                   |
|--------|---------|------------------------|-----------------------------------------------|
| GET    | /hello  | `X-API-VERSION: x.y.z` | Returns greeting based on API version header. |

Current logic (in `HelloController`):
- `1.0.0` → `hello SpringBoot 1.0.0`
- `2.0.0` → `hello SpringBoot 2.0.0`
- Any other version → `400 Bad Request` with body `Unsupported API version`
- (If a default value is configured for the header, missing header may map to `1.0.0` — adjust if you want it required.)

## API Versioning
Right now the version is conveyed via a custom header `X-API-VERSION`.
If you want to make the version header mandatory (reject missing header) remove the `defaultValue` attribute from the `@RequestHeader` in `HelloController` and explicitly handle `null` / empty.

Example (strict):
```java
@GetMapping("/hello")
public ResponseEntity<String> sayHello(@RequestHeader("X-API-VERSION") String version) {
    if (version == null || version.isBlank()) {
        return ResponseEntity.badRequest().body("Missing API version");
    }
    // ... same version checks
}
```

## Using RestClient
Spring's `RestClient` (Spring Framework 6+) offers a fluent, synchronous HTTP client as a modern alternative to `RestTemplate`.

Simple usage:
```java
RestClient client = RestClient.builder().baseUrl("http://localhost:8080").build();
String body = client.get()
    .uri("/hello")
    .header("X-API-VERSION", "1.0.0")
    .retrieve()
    .body(String.class);
```

Obtain status + body:
```java
ResponseEntity<String> entity = client.get()
    .uri("/hello")
    .header("X-API-VERSION", "2.0.0")
    .exchange(String.class);
int status = entity.getStatusCode().value();
String body = entity.getBody();
```

## Asserting HTTP Status in Tests
Prefer capturing the `ResponseEntity` instead of relying on exceptions for 4xx / 5xx.

```java
ResponseEntity<String> response = restClient.get()
    .uri("/hello")
    .header("X-API-VERSION", "3.0.0") // unsupported
    .exchange(String.class);
assertEquals(400, response.getStatusCode().value());
assertEquals("Unsupported API version", response.getBody());
```

If you DO use `.retrieve()`, note 4xx/5xx responses raise a `RestClientResponseException` by default:
```java
assertThrows(RestClientResponseException.class, () ->
    restClient.get().uri("/hello").header("X-API-VERSION","9.9.9").retrieve().body(String.class)
);
```

## Migrating from RestTemplate
Typical RestTemplate call:
```java
String body = restTemplate.getForObject("http://localhost:8080/hello", String.class);
```
Equivalent `RestClient` call:
```java
String body = restClient.get().uri("/hello").retrieve().body(String.class);
```

Key differences:
- Fluent builder per-request.
- Cleaner chaining for headers and URI customization.
- Richer retrieval options (`retrieve()` vs `exchange()`)
- Consistent with `WebClient` style (reactive counterpart) but synchronous.

## Common Gradle Commands
```bash
./gradlew clean          # Clean build output
./gradlew build          # Full build + tests
./gradlew test           # Run tests
./gradlew bootRun        # Run the app in dev mode
./gradlew dependencies   # Inspect dependency tree
```

## Next Ideas
- Add OpenAPI / Swagger (springdoc-openapi)
- Add validation + error handler (`@ControllerAdvice`)
- Introduce property-based tests / Testcontainers
- Enforce required API version header
- Add CI workflow (GitHub Actions)

## License
Project license placeholder (add your chosen license).

---
Feel free to adapt this README as the project evolves.

