# Smart Campus Sensor & Room Management API

> **5COSC022W Client-Server Architectures — Coursework 2025/26**  
> A RESTful API built with JAX-RS (Jersey) and Apache Tomcat for managing campus rooms and IoT sensors.

---

## Table of Contents

1. [API Design Overview](#api-design-overview)
2. [Technology Stack](#technology-stack)
3. [Project Structure](#project-structure)
4. [How to Build & Run](#how-to-build--run)
5. [Sample curl Commands](#sample-curl-commands)
6. [API Endpoints Reference](#api-endpoints-reference)
7. [Report — Answers to Specification Questions](#report--answers-to-specification-questions)

---

## API Design Overview

This API follows RESTful architectural principles to provide a backend system for the University's Smart Campus initiative. The system manages two primary resource types — **Rooms** and **Sensors** — with a sub-resource relationship for **Sensor Readings**.

### Key Design Decisions

- **Resource Hierarchy**: `Rooms` are the top-level resource. `Sensors` belong to rooms via a foreign key (`roomId`). `SensorReadings` are sub-resources of `Sensors`, accessible via a nested path (`/sensors/{id}/readings`).
- **In-Memory Storage**: Data is stored using `HashMap` and `ArrayList` structures in a shared static `DataStore` class, as required by the coursework specification.
- **Versioned Entry Point**: All endpoints are served under `/api/v1`, defined using `@ApplicationPath("/api/v1")`.
- **Exception Mapping**: All error scenarios are handled by dedicated `ExceptionMapper` implementations, ensuring no raw stack traces are ever exposed.
- **Observability**: A JAX-RS filter (`ApiLoggingFilter`) logs every incoming request and outgoing response automatically.
- **HATEOAS**: The Discovery endpoint at `GET /api/v1` returns resource links, enabling clients to navigate the API without hardcoding URLs.

### Resource Model

```
GET /api/v1                          → Discovery / API metadata
/api/v1/rooms                        → Room collection
/api/v1/rooms/{roomId}               → Individual room
/api/v1/sensors                      → Sensor collection (supports ?type= filter)
/api/v1/sensors/{sensorId}           → Individual sensor
/api/v1/sensors/{sensorId}/readings  → Reading sub-resource (historical log)
```

---

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| API Framework | JAX-RS (Jakarta EE) via Jersey 3.x |
| Build Tool | Apache Maven |
| Server | Apache Tomcat 10.1.54 |
| IDE | NetBeans 29 |
| Data Storage | Java `HashMap` / `ArrayList` |
| JSON Serialisation | Jackson (via Jersey Media JSON) |

---

## Project Structure

```
SmartCampusAPI/
├── src/main/java/com/mycompany/smartcampusapi/
│   ├── JakartaRestConfiguration.java
│   ├── DiscoveryResource.java
│   ├── RoomResource.java
│   ├── SensorResource.java
│   ├── SensorReadingResource.java
│   ├── models/
│   │   ├── Room.java
│   │   ├── Sensor.java
│   │   └── SensorReading.java
│   ├── database/
│   │   └── DataStore.java
│   ├── exceptions/
│   │   ├── ResourceNotFoundException.java
│   │   ├── ResourceNotFoundMapper.java
│   │   ├── RoomNotEmptyException.java
│   │   ├── RoomNotEmptyExceptionMapper.java
│   │   ├── LinkedResourceNotFoundException.java
│   │   ├── LinkedResourceNotFoundExceptionMapper.java
│   │   ├── SensorUnavailableException.java
│   │   ├── SensorUnavailableExceptionMapper.java
│   │   └── GlobalExceptionMapper.java
│   └── filters/
│       └── ApiLoggingFilter.java
├── src/main/webapp/WEB-INF/
│   └── web.xml
└── pom.xml
```

---

## How to Build & Run

### Prerequisites

- Java JDK 21+
- Apache Maven 3.8+
- Apache Tomcat 10.1.54

### Step 1 — Clone the Repository

```bash
git clone https://github.com/NethmikaJayasooriya/SmartCampusAPI.git
cd SmartCampusAPI
```

### Step 2 — Build with Maven

```bash
mvn clean package
```

This produces a `.war` file inside the `target/` directory.

### Step 3 — Deploy to Tomcat

Copy the generated `.war` file to Tomcat's `webapps/` directory:

```bash
cp target/SmartCampusAPI-1.0-SNAPSHOT.war /path/to/tomcat/webapps/SmartCampusAPI.war
```

Then start Tomcat:

```bash
/path/to/tomcat/bin/startup.sh
```

### Step 4 — Verify the Server is Running

```bash
curl http://localhost:8080/SmartCampusAPI/api/v1/
```

Expected response:

```json
{
  "version": "v1.0",
  "admin_contact": "admin@smartcampus.ac.uk",
  "description": "Smart Campus Sensor & Room Management API",
  "resources": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  }
}
```

---

## Sample curl Commands

### 1. Discover the API

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/
```

### 2. Create a Room

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id": "EC-204", "name": "Engineering Computing Lab", "capacity": 40}'
```

### 3. Register a Sensor and Link it to a Room

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id": "TP-07", "type": "Temperature", "status": "ACTIVE", "roomId": "EC-204"}'
```

### 4. Post a Sensor Reading

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TP-07/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 26.3}'
```

### 5. Filter Sensors by Type

```bash
curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=Temperature"
```

### 6. Attempt to Delete a Room with Active Sensors (409 Conflict)

```bash
curl -X DELETE http://localhost:8080/SmartCampusAPI/api/v1/rooms/EC-204
```

### 7. Attempt to Register a Sensor with a Non-Existent Room (422 Unprocessable Entity)

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id": "HM-11", "type": "Humidity", "status": "ACTIVE", "roomId": "XX-999"}'
```

---

## API Endpoints Reference

| Method | Endpoint | Description | Success Code |
|---|---|---|---|
| GET | `/api/v1/` | Discovery — returns API metadata and resource links | 200 |
| GET | `/api/v1/rooms` | List all rooms | 200 |
| POST | `/api/v1/rooms` | Create a new room | 201 |
| GET | `/api/v1/rooms/{roomId}` | Get a specific room by ID | 200 |
| DELETE | `/api/v1/rooms/{roomId}` | Delete a room (blocked if sensors exist) | 204 |
| GET | `/api/v1/sensors` | List all sensors (supports `?type=` filter) | 200 |
| POST | `/api/v1/sensors` | Register a new sensor (validates roomId) | 201 |
| GET | `/api/v1/sensors/{sensorId}` | Get a specific sensor by ID | 200 |
| GET | `/api/v1/sensors/{sensorId}/readings` | Get all historical readings for a sensor | 200 |
| POST | `/api/v1/sensors/{sensorId}/readings` | Post a new reading (blocked if MAINTENANCE) | 201 |

### Error Responses

| Scenario | HTTP Status | Exception Class |
|---|---|---|
| Room or Sensor not found | 404 Not Found | `ResourceNotFoundException` |
| Delete room with active sensors | 409 Conflict | `RoomNotEmptyException` |
| Sensor assigned to non-existent room | 422 Unprocessable Entity | `LinkedResourceNotFoundException` |
| Post reading to MAINTENANCE sensor | 403 Forbidden | `SensorUnavailableException` |
| Any unexpected server error | 500 Internal Server Error | `GlobalExceptionMapper` |

---

## Report — Answers to Specification Questions

### Part 1.1 — JAX-RS Resource Lifecycle

By default, JAX-RS creates a new instance of a resource class for every HTTP request. This means any data stored as an instance variable would be lost once the request is done.

To solve this, I stored all data in a separate `DataStore` class using `static` HashMaps. Static fields belong to the class itself, not any instance, so the data stays alive for the entire server lifetime. One downside is that static shared data can cause race conditions when multiple requests try to write at the same time. In a production system this would be handled using `ConcurrentHashMap`, but for this coursework a standard HashMap is sufficient.

---

### Part 1.2 — HATEOAS

HATEOAS means the API response includes links to related resources, so the client does not need to guess or hardcode URLs. My Discovery endpoint returns a `resources` map with the URLs for rooms and sensors. A client only needs to know the base URL — it can find everything else from the response.

The main benefit over static documentation is that if URLs change in a future version, clients that follow links from the response will still work. With static docs, every URL change would break existing clients and require documentation updates.

---

### Part 2.1 — Returning IDs vs Full Objects

Returning only IDs keeps responses small, but the client then has to make a separate request for each room to get its details — this is inefficient. Returning full objects costs more bandwidth per call but gives the client everything in one request, which is better for a dashboard that needs to display room names and capacities. I chose to return full objects in `GET /rooms` for this reason.

---

### Part 2.2 — Is DELETE Idempotent?

Yes, DELETE is idempotent. Idempotent means sending the same request multiple times leaves the server in the same state.

In my implementation, the first DELETE removes the room and returns `204 No Content`. If the same request is sent again, the room is already gone so the server returns `404 Not Found`. The server state is the same after both calls — the room does not exist. The response code is different but the state is consistent, which is what idempotency requires.

---

### Part 3.1 — @Consumes and Content-Type Mismatch

If a client sends a request with `Content-Type: text/plain` or `application/xml` to a method annotated with `@Consumes(MediaType.APPLICATION_JSON)`, Jersey will reject it automatically and return `415 Unsupported Media Type` without even calling the method. This is handled by the JAX-RS framework's content negotiation — no custom code is needed. It protects the API from receiving unexpected or malformed data formats.

---

### Part 3.2 — @QueryParam vs @PathParam for Filtering

A URL path identifies a specific resource. Using `/sensors/type/CO2` suggests that `CO2` is a sub-resource, which is semantically wrong — the collection itself has not changed.

A query parameter like `?type=CO2` correctly means we are filtering the same collection. It is also optional by design, so `GET /sensors` and `GET /sensors?type=Temperature` both refer to the same resource with different views. Query parameters can also be combined easily (e.g. `?type=CO2&status=ACTIVE`) without needing new routes, which makes filtering much more flexible and scalable.

---

### Part 4.1 — Sub-Resource Locator Pattern

Instead of putting all the reading logic inside `SensorResource`, I used a sub-resource locator that delegates to a separate `SensorReadingResource` class. This keeps each class focused on one responsibility.

The main benefit is maintainability — if reading logic grows more complex later, it can be changed in one place without touching sensor logic. In large APIs with many nested paths, putting everything in one class creates a huge, hard-to-read controller. The sub-resource pattern avoids this by splitting logic across focused, smaller classes that mirror the resource hierarchy.

---

### Part 5.1 — Why 422 Instead of 404

`404 Not Found` is the correct code when the URL itself points to something that does not exist. `422 Unprocessable Entity` is used when the URL is valid and the JSON is well-formed, but something inside the payload is semantically wrong.

When a client posts a sensor with `roomId: "XX-999"`, the endpoint `/api/v1/sensors` exists and the JSON is valid — but the room being referenced does not exist. Using 404 here would confuse the client into thinking they called the wrong URL. Using 422 clearly tells them the problem is inside their request body, not the URL.

---

### Part 5.2 — Cybersecurity Risks of Stack Traces

Exposing a Java stack trace leaks internal system details that an attacker can use. Specifically:

- **Package and class names** reveal the internal structure of the application, helping attackers target specific components.
- **Library names and versions** can be cross-referenced with public vulnerability databases (CVEs) to find known exploits.
- **File paths** from the build environment can expose server directory structure.
- **Method call sequences** reveal application logic and potential weak points.

My `GlobalExceptionMapper<Throwable>` catches all unexpected errors and returns a clean `{"error": "Internal Server Error"}` JSON response with no internal details exposed to the client.
