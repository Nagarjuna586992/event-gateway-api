Event Ledger System
Overview
Event Ledger System is a microservices-based application that processes financial events such as credits and debits against customer accounts.
The solution consists of two independent Spring Boot services:
•	Event Gateway Service – Public-facing API that receives events from clients.
•	Account Service – Internal service responsible for maintaining account transactions and balances.
The system is designed to be reliable, fault-tolerant, and production-ready. It supports duplicate request prevention, distributed tracing, structured logging, health monitoring, and resilient service-to-service communication.
________________________________________
Business Flow
Imagine a banking system where money can be credited or debited from customer accounts.
Example
1.	Client sends a CREDIT event of ₹100.
2.	Gateway validates the request.
3.	Gateway forwards the request to Account Service.
4.	Account Service stores the transaction.
5.	Balance is recalculated.
6.	Updated balance is returned to the client.
If the same event is accidentally sent again, the system recognizes it as a duplicate and prevents double processing.
________________________________________
Architecture
+---------------------+
|     Client App      |
+----------+----------+
           |
           v
+---------------------+
|  Event Gateway API  |
|      Port 8080      |
+----------+----------+
           |
     OpenFeign
           |
           v
+---------------------+
|   Account Service   |
|      Port 8081      |
+----------+----------+
           |
           v
+---------------------+
|      H2 Database    |
+---------------------+
________________________________________
Key Features
Event Processing
Supports:
•	CREDIT transactions
•	DEBIT transactions
________________________________________
Idempotency
Duplicate events are automatically detected using a unique event identifier.
Example:
Event ID = E-100
If the same event arrives again:
Status = duplicate
instead of processing it twice.
________________________________________
Out-of-Order Event Handling
Events may arrive in any order.
Example:
11:00 AM Credit ₹100
10:00 AM Debit ₹20
The system stores timestamps and computes balances correctly regardless of arrival sequence.
________________________________________
Distributed Tracing
Each request carries a trace identifier.
Example:
X-Trace-Id: abc123
This trace ID appears in logs across all services, making troubleshooting easier.
________________________________________
Structured JSON Logging
Logs are produced in JSON format.
Example:
{
  "service":"event-gateway",
  "traceId":"abc123",
  "level":"INFO",
  "message":"Event received"
}
________________________________________
Circuit Breaker
When Account Service becomes unavailable:
•	Requests do not continuously retry.
•	Failures are isolated.
•	Meaningful responses are returned.
Implemented using:
•	Resilience4j Circuit Breaker
________________________________________
Monitoring
Health and metrics endpoints are exposed using Spring Boot Actuator.
Examples:
/actuator/health
/actuator/metrics
________________________________________
Technology Stack
Technology	Purpose
Java 17	Programming Language
Spring Boot 3.3.12	Application Framework
Spring Web	REST APIs
Spring Data JPA	Persistence Layer
H2 Database	In-Memory Database
OpenFeign	Service Communication
Resilience4j	Circuit Breaker
Micrometer	Metrics Collection
Actuator	Health Monitoring
Logback	Structured Logging
JUnit 5	Testing
WireMock	Integration Testing
Docker	Containerization
Docker Compose	Multi-Service Startup
________________________________________
Prerequisites
Install the following:
•	Java 17+
•	Maven 3.9+
•	Docker Desktop (optional)
Verify installations:
java -version
mvn -version
docker --version
________________________________________
Project Structure
event-ledger-system
|
├── account-service
│
├── event-gateway
│
├── docker-compose.yml
│
└── README.md
________________________________________
Build the Project
Build Account Service:
cd account-service
mvn clean package
Build Gateway Service:
cd event-gateway
mvn clean package
Build everything from root:
mvn clean package
Successful build generates:
target/*.jar
________________________________________
Run the Application Locally
Start Account Service
Open Terminal 1:
cd account-service

mvn spring-boot:run
Application starts at:
http://localhost:8081
Health Check:
http://localhost:8081/actuator/health
________________________________________
Start Event Gateway
Open Terminal 2:
cd event-gateway

mvn spring-boot:run
Application starts at:
http://localhost:8080
Health Check:
http://localhost:8080/actuator/health
________________________________________
Run Using Executable JAR
Account Service:
java -jar target/account-service.jar
Gateway Service:
java -jar target/event-gateway.jar
________________________________________
Run with Docker
Build JARs
mvn clean package
Start Containers
docker compose up --build
Verify Services
Gateway:
http://localhost:8080
Account Service:
http://localhost:8081
Stop Containers
docker compose down
________________________________________
API Usage
Create Event
Request
POST /events
Sample Request
{
  "eventId":"E-100",
  "accountId":"A-1",
  "type":"CREDIT",
  "amount":100.00,
  "currency":"USD",
  "eventTimestamp":"2026-01-01T10:00:00Z"
}
cURL Example
curl -X POST http://localhost:8080/events \
-H "Content-Type: application/json" \
-H "X-Trace-Id: demo-1" \
-d '{
  "eventId":"E-100",
  "accountId":"A-1",
  "type":"CREDIT",
  "amount":100.00,
  "currency":"USD",
  "eventTimestamp":"2026-01-01T10:00:00Z"
}'
Sample Response
{
    "eventId": "evt-002",
    "accountId": "acct-123",
    "status": "processed",
    "newBalance": 150.00,
    "processedAt": "2026-06-04T00:55:37.0873879+05:30"
}
________________________________________
Get Account Balance
Request
GET /accounts/{accountId}/balance
Example
curl http://localhost:8081/accounts/A-1/balance
Response
{
  "accountId":"A-1",
  "balance":100.00
}
________________________________________
Running Test Cases
Run all tests:
mvn test
Run tests with detailed output:
mvn clean test
Run a specific test class:
mvn -Dtest=EventControllerIT test
Run a specific test method:
mvn -Dtest=EventControllerIT#createEvent test
________________________________________
Test Coverage
Integration tests validate:
Event Gateway
•	Event creation
•	Duplicate event handling
•	Validation failures
•	Trace ID propagation
•	Account Service unavailable scenario
•	Circuit breaker fallback
Account Service
•	Credit transactions
•	Debit transactions
•	Duplicate requests
•	Balance calculation
•	Out-of-order event processing
________________________________________
Monitoring Endpoints
Gateway:
http://localhost:8080/actuator/health
http://localhost:8080/actuator/metrics
Account Service:
http://localhost:8081/actuator/health
http://localhost:8081/actuator/metrics
________________________________________
Failure Handling
The system includes:
•	Validation error handling
•	Duplicate event detection
•	Circuit breaker protection
•	Timeout handling
•	Structured error responses
________________________________________
Conclusion
The Event Ledger System demonstrates a production-ready microservices architecture using Spring Boot. It showcases event-driven account processing, resilience patterns, distributed tracing, monitoring, and automated testing while remaining lightweight and easy to run locally using Maven or Docker.
