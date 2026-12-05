# SmartPark – Parking Management System

A RESTful Parking Management System developed using Java and Spring Boot as part of the Hitachi coding examination.

The application provides secure API endpoints for managing parking lots, registering vehicles, handling vehicle check-ins and check-outs, calculating parking fees, and monitoring parking availability.

## 1. Technologies Used

- **Java 17**
- **Spring Boot**
- **Spring Security**
- **JWT Authentication**
- **Spring Data JPA / Hibernate**
- **H2 In-Memory Database**
- **Maven**
- **Lombok**
- **Jakarta Bean Validation**
- **JUnit / Mockito**

## 2. Features

### Authentication and Security
- JWT-based authentication.
- Secure REST API endpoints using Spring Security.
- Stateless authentication.
- Bearer token validation.
- Public login endpoint.

### Parking Lot Management
- Register new parking lots.
- Manage parking lot information.
- Monitor parking lot capacity.
- View parking availability and occupancy status.

### Vehicle Management
- Register vehicles with their license plate numbers.
- Support different vehicle types:
    - CAR
    - MOTORCYCLE
    - TRUCK
- Track vehicle parking status.
- Retrieve vehicle information.

### Parking Operations
- Check in vehicles to available parking spaces.
- Check out vehicles using their license plate numbers.
- Calculate parking fees upon checkout.
- Automatically update parking lot availability after checkout.

### Automatic Parking Expiration
- Scheduled background process checks parked vehicles every 60 seconds.
- Vehicles parked for more than 15 minutes are automatically checked out.
- Releases the occupied parking space.
- Updates the vehicle's parking status.

## 3. Prerequisites

Before running the application, ensure the following are installed:

- Java Development Kit (JDK) 17 or higher
- Apache Maven 3.8 or higher
- IntelliJ IDEA or another Java IDE
- Postman (for API testing)

## 4. Installation and Setup

**Step 1: Clone the repository**

```bash
git clone https://github.com/rmgettyb/smartpark-management-system.git
```

**Step 2: Configure application properties**

Update your `application.yml` with the appropriate configuration.

Example:

```yaml
spring:
  application:
    name: hitachi-exam

  datasource:
    url: jdbc:h2:mem:smartparkdb
    driver-class-name: org.h2.Driver
    username: sa
    password:

  h2:
    console:
      enabled: true
      path: /h2-console

  jpa:
    hibernate:
      ddl-auto: create
    show-sql: true
    defer-datasource-initialization: true

  jackson:
    mapper:
      accept-case-insensitive-enums: true

jwt:
  secret: P31Cqb4dHIZCO25hqIVbkp4KCqbNfwOjB7xKgfzkDv0=
  expiration: 3600000

app:
  auth:
    username: admin
    password: admin123
```

**Step 3: Build the application**

```bash
mvn clean install
```

**Step 4: Run the application**

```bash
mvn spring-boot:run
```

Alternatively, run the main Spring Boot application class directly from your IDE.

The application will be available at:

```text
http://localhost:8080
```

## 5. Database Configuration

The application uses an H2 in-memory database.

**H2 Console:**

```text
http://localhost:8080/h2-console
```

Connection details:

| Property | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:smartparkdb` |
| Username | `sa` |
| Password | Leave blank |
| Driver | `org.h2.Driver` |

**Note:** Since the application uses an in-memory database, database records are cleared when the application shuts down.

## 6. API Authentication

All protected API endpoints require a valid JWT Bearer token.

### Login

**Endpoint:**

```http
POST /api/auth/login
```

**Request Body:**

```json
{
  "username": "admin",
  "password": "admin123"
}
```

The response contains a JWT token.

Use the generated token in subsequent requests.

**Authorization Header:**

```http
Authorization: Bearer P31Cqb4dHIZCO25hqIVbkp4KCqbNfwOjB7xKgfzkDv0=
```

### Security Configuration

| Endpoint | Access |
|---|---|
| `/api/auth/**` | Public |
| Other API endpoints | Authenticated |

## 7. API Endpoints

The following endpoints provide the main application operations.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/login` | Authenticate user and generate JWT |

### Parking Lot Management

| Method | Endpoint | Description                                                                                               |
|---|---|-----------------------------------------------------------------------------------------------------------|
| POST | `/api/v1/parking-lots` | Register a parking lot                                                                                    |
| GET | `/api/v1/parking-lots/view` | Retrieve occupancy, availability and vehicles currently parked in a lot |

### Vehicle Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/vehicle` | Register a vehicle |

### Parking Operations

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/parking-lots/check-in` | Check in a vehicle |
| POST | `/api/v1/parking-lots/check-out` | Check out a vehicle using its license plate number |

### Sample requests

The login endpoint is public. For all other requests, include `Authorization: Bearer <accessToken>` and `Content-Type: application/json`. The default credentials are configured under `app.auth` in `src/main/resources/application.yaml`.

#### 1. Log in

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "admin",
  "password": "admin123"
}
```

Copy the `accessToken` from the response and use it as the Bearer token in the protected API requests below.

#### 2. Register a parking lot

```http
POST /api/v1/parking-lots
Authorization: Bearer <accessToken>
Content-Type: application/json
```

```json
{
  "location": "Downtown",
  "capacity": 40,
  "costPerMinute": 0.50
}
```

Use the returned `parkingLotId` in the view and check-in requests.

#### 3. View a parking lot

```http
GET /api/v1/parking-lots/view
Authorization: Bearer <accessToken>
Content-Type: application/json
```

Request body:

```json
{
  "parkingLotId": "024967f9-0f70-49a0-be38-df646db1e660"
}
```

This endpoint expects a request body on a GET. Some HTTP clients do not support GET bodies; use Postman or a client that does.

#### 4. Register a vehicle

```http
POST /api/v1/vehicle
Authorization: Bearer <accessToken>
Content-Type: application/json
```

```json
{
  "licensePlate": "ABC-123",
  "type": "CAR",
  "ownersName": "Alex Smith"
}
```

Valid `type` values are `CAR`, `MOTORCYCLE`, and `TRUCK`. License plates may contain letters, numbers, and dashes; owner names may contain letters and spaces.

#### 5. Check a vehicle in

Register the vehicle first and provide a valid lot ID (such as the ID returned when creating a parking lot).

```http
POST /api/v1/parking-lots/check-in
Authorization: Bearer <accessToken>
Content-Type: application/json
```

```json
{
  "parkingLotId": "024967f9-0f70-49a0-be38-df646db1e660",
  "licensePlate": "ABC-123"
}
```

#### 6. Check a vehicle out

```http
POST /api/v1/parking-lots/check-out
Authorization: Bearer <accessToken>
Content-Type: application/json
```

```json
{
  "licensePlate": "ABC-123"
}
```

The response includes check-in and check-out times and the calculated `parkingFee`.

## 8. Automatic Parking Expiration

The application implements a scheduled task to automatically release parking spaces occupied for more than 15 minutes.

**Process:**

1. The scheduler executes every 60 seconds.
2. Retrieves vehicles currently assigned to parking spaces.
3. Checks their parking timestamps.
4. Identifies vehicles that have exceeded the 15-minute limit.
5. Automatically updates their parking status.
6. Releases their assigned parking spaces.

This ensures that expired parking sessions do not occupy available parking capacity.

## 9. Running Tests

To execute the unit and integration tests, run:

```bash
mvn test
```

To perform a complete build and execute tests:

```bash
mvn clean install
```

## 10. Error Handling and Validation

The application implements request validation and centralized exception handling.

Examples of handled scenarios include:

- Invalid request parameters.
- Missing required fields.
- Duplicate vehicle license plates.
- Non-existent parking lots or vehicles.
- Parking lot capacity exceeded.
- Vehicle already checked in.
- Vehicle not currently parked.
- Unauthorized or invalid JWT tokens.

Appropriate HTTP status codes and error responses are returned when requests cannot be processed.

## 11. Project Structure

```text
src
 ├── main
 │    ├── java
 │    │    └── com.rmgetty.hitachi.hitachi_exam
 │    │         ├── common
 │    │         ├── config
 │    │         ├── controller
 │    │         ├── dto
 │    │         ├── entity
 │    │         ├── enums
 │    │         ├── exception
 │    │         ├── repository
 │    │         ├── scheduler
 │    │         ├── security
 │    │         ├── service
 │    │         └── SmartParkApplication.java
 │    │
 │    └── resources
 │         ├── application.yml
 │         ├── data.sql
 │         └── ...
 │
 └── test
      └── java
```

## 12. Author

**Rm Getty Bautista**

Java Software Developer

Developed as part of the Hitachi Parking Management System Coding Examination.