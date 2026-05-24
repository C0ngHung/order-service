# order-service

The **Order Domain** microservice for the `microservice` system. It manages order data and exposes a REST API for order operations. It registers itself with the Eureka Discovery Server so that the API Gateway can route traffic to it dynamically.

---

## Service Profile

| Property        | Value                                |
| :-------------- | :----------------------------------- |
| **Module**      | `order-service`                      |
| **Port**        | `8082`                               |
| **Role**        | Order domain management (CRUD)       |
| **Spring Boot** | 4.0.6                                |
| **Database**    | H2 In-Memory (`jdbc:h2:mem:orderdb`) |
| **ORM**         | Spring Data JPA / Hibernate          |
| **Eureka**      | Registers as `order-service`         |

---

## Spring Initializr Setup

Here is the Spring Initializr configuration used to bootstrap the Order Service:

![Spring Initializr Setup](./images/Spring%20Initializr.png)

> [!NOTE]
> `Eureka Discovery Client` was manually added to the codebase post-initialization to connect this domain service to the registry.

---

## Dependencies

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-webmvc'
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-h2console'
    implementation 'org.springframework.cloud:spring-cloud-starter-netflix-eureka-client'
    runtimeOnly 'com.h2database:h2'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
}

dependencyManagement {
    imports {
        mavenBom "org.springframework.cloud:spring-cloud-dependencies:2025.1.1"
    }
}
```

---

## Configuration

```yaml
server:
  port: 8082

spring:
  application:
    name: order-service

  datasource:
    url: jdbc:h2:mem:orderdb
    driver-class-name: org.h2.Driver

  jpa:
    hibernate:
      ddl-auto: update

  h2:
    console:
      enabled: true

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

---

## Domain Model

### `Order` Entity

> **Note:** The `Order` entity is currently a skeleton class. The following fields represent the recommended initial domain model.

| Field      | Type      | Constraints           | Description                  |
| :--------- | :-------- | :-------------------- | :--------------------------- |
| `id`       | `Long`    | `@Id`, auto-generated | Primary key (IDENTITY)       |
| `userId`   | `Long`    | —                     | Reference to the owning user |
| `product`  | `String`  | —                     | Name or code of the product  |
| `quantity` | `Integer` | —                     | Number of units ordered      |
| `status`   | `String`  | —                     | Order lifecycle status       |

---

## API Endpoints

Base path: `/api/orders`
Accessible directly at `http://localhost:8082` or via the gateway at `http://localhost:8080`.

> **Note:** Controllers and repository are not yet implemented. The following represents the planned API contract to be built.

| Method | Path          | Description         | Request Body        | Response Body             |
| :----- | :------------ | :------------------ | :------------------ | :------------------------ |
| `POST` | `/api/orders` | Place a new order   | `Order` JSON object | Created `Order` with `id` |
| `GET`  | `/api/orders` | Retrieve all orders | —                   | `List<Order>` JSON array  |

### Sample: Place an Order

**Request:**

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "product": "Spring Boot in Action",
    "quantity": 2,
    "status": "PENDING"
  }'
```

**Response:** `200 OK`

```json
{
  "id": 1,
  "userId": 1,
  "product": "Spring Boot in Action",
  "quantity": 2,
  "status": "PENDING"
}
```

### Sample: Get All Orders

**Request:**

```bash
curl http://localhost:8080/api/orders
```

**Response:** `200 OK`

```json
[
  {
    "id": 1,
    "userId": 1,
    "product": "Spring Boot in Action",
    "quantity": 2,
    "status": "PENDING"
  }
]
```

---

## H2 Console (Development Only)

The in-browser H2 database console is available at:

**http://localhost:8082/h2-console**

| Field    | Value                 |
| :------- | :-------------------- |
| JDBC URL | `jdbc:h2:mem:orderdb` |
| Username | `sa`                  |
| Password | _(leave blank)_       |

> The H2 console is for **development and debugging only**. Disable it in any non-local profile by setting `spring.h2.console.enabled: false`.

---

## Running the Service

> **Requires:** `discovery-server` must be running first.

```bash
cd order-service
./gradlew bootRun
```

Verify registration at **http://localhost:8761** — the instance `ORDER-SERVICE` should appear with status **UP**.

---

## Startup Dependency

| Start Order | Service                                                 |
| :---------: | :------------------------------------------------------ |
|     1st     | `discovery-server`                                      |
|     2nd     | `api-gateway`                                           |
|   **3rd**   | `order-service` ← Start here (alongside `user-service`) |
