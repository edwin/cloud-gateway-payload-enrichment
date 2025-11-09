# Cloud Gateway Payload Enrichment

A Spring Cloud Gateway application that demonstrates how to intercept and modify API request payloads before forwarding them to backend services.

## Overview

This project showcases a common microservices pattern where an API Gateway serves as an intermediary between clients and backend services, with the ability to enrich or modify the payload data in transit. The example implementation modifies JSON payloads by changing the "firstname" field to "Xxx" for all POST and PUT requests to the `/api/**` endpoints.

## Features

- **Request Payload Modification**: Intercepts and modifies JSON request bodies
- **Method-Based Routing**: Only processes POST and PUT requests
- **CORS Support**: Automatically adds CORS headers to responses
- **Circuit Breaking**: Includes Resilience4j for circuit breaking capabilities
- **JWT Support**: Includes JWT libraries for authentication (not implemented in the example)

## Technologies

- Java 21
- Spring Boot 3.2.10
- Spring Cloud Gateway
- Spring Cloud Config (disabled by default)
- Resilience4j
- WireMock (for testing)
- REST Assured (for API testing)

## Getting Started

### Prerequisites

- Java 21 or higher
- Maven 3.6 or higher

### Building the Application

```bash
mvn clean install
```

### Running the Application

```bash
mvn spring:boot run
```

Or run the JAR file directly:

```bash
java -jar target/cloud-gateway-payload-enrichment-1.0-SNAPSHOT.jar
```

The application will start on port 8080 by default.

## Configuration

The application can be configured through the `application.properties` file:

```properties
spring.application.name=cloud-gateway-payload-enrichment
server.port=8080

# logging
logging.level.root=INFO
logging.level.com.edw=DEBUG

spring.cloud.config.enabled=false
```

### Backend Service Configuration

The backend service URL can be configured using the `backend.uri` property:

```properties
backend.uri=http://your-backend-service:8089/
```

By default, it points to `http://localhost:8089/`.

## API Usage

Send a POST or PUT request to any path under `/api/` with a JSON body, and the gateway will modify the "firstname" field to "Xxx" before forwarding the request to the backend service.

### Example

**Request:**
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"firstname":"Ryoko", "lastname":"Hirosue", "id":29,"gender":"F"}'
```

**Modified request forwarded to backend:**
```json
{"firstname":"Xxx", "lastname":"Hirosue", "id":29,"gender":"F"}
```

## Testing

The project includes integration tests using WireMock to simulate the backend service. Run the tests with:

```bash
mvn test
```

## License

This project is open source and available under the [MIT License](LICENSE).

## Author

Muhammad Edwin < edwin at redhat dot com >
