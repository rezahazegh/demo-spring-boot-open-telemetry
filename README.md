# Spring Boot OpenTelemetry Demo

A comprehensive demonstration of OpenTelemetry integration with Spring Boot, showcasing distributed tracing, custom metrics, structured logging, and automatic instrumentation for REST APIs and database operations using Jaeger as the observability backend.

## 📋 Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Viewing Traces in Jaeger](#viewing-traces-in-jaeger)
- [OpenTelemetry Concepts Demonstrated](#opentelemetry-concepts-demonstrated)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)

## ✨ Features

This demo application showcases:

- **Automatic Instrumentation**: HTTP requests, database queries, and exceptions are automatically traced
- **Custom Spans**: Manual span creation with `@WithSpan` annotation for business logic
- **Custom Metrics**: Micrometer-based metrics (counters, timers) exported to OpenTelemetry
- **Structured Logging**: Logs include trace IDs for correlation with distributed traces
- **Multi-Layer Tracing**: End-to-end request tracking across Controller → Service → Repository layers
- **Span Attributes & Events**: Rich contextual information and lifecycle events in traces
- **Database Integration**: Auto-instrumented JPA/Hibernate queries with H2 database

## 🛠 Technology Stack

- **Java 21**
- **Spring Boot 4.0.1**
  - Spring Web (REST APIs)
  - Spring Data JPA (Database access)
  - Spring Boot Actuator (Metrics endpoints)
- **OpenTelemetry Spring Boot Starter 2.10.0-alpha**
- **Micrometer OTLP Registry** (Metrics export)
- **H2 Database** (In-memory database)
- **Jaeger** (Distributed tracing backend)
- **Maven** (Build tool)

## 📦 Prerequisites

Before running this application, ensure you have:

- **Java 21** or later installed ([Download](https://adoptium.net/))
- **Maven 3.6+** installed ([Download](https://maven.apache.org/download.cgi))
- **Docker** and **Docker Compose** installed ([Download](https://www.docker.com/get-started))
- A terminal/command prompt

## 📁 Project Structure

```
demo-spring-boot-open-telemetry/
├── src/
│   └── main/
│       ├── java/dev/hazegh/demo_spring_boot_open_telemetry/
│       │   ├── controller/
│       │   │   └── TaskController.java          # REST API endpoints
│       │   ├── service/
│       │   │   └── TaskService.java             # Business logic with custom spans
│       │   ├── repository/
│       │   │   └── TaskRepository.java          # Data access layer
│       │   ├── model/
│       │   │   └── Task.java                    # JPA entity
│       │   └── DemoSpringBootOpenTelemetryApplication.java
│       └── resources/
│           └── application.properties            # OpenTelemetry configuration
├── docker-compose.yml                            # Jaeger setup
├── pom.xml                                       # Maven dependencies
└── README.md                                     # This file
```

## 🚀 Getting Started

### Step 1: Start Jaeger

First, start the Jaeger backend using Docker Compose:

```bash
docker-compose up -d
```

This will start Jaeger with OTLP receivers enabled. Verify it's running:

```bash
docker ps
```

You should see a container named `jaeger-opentelemetry` running.

### Step 2: Build the Application

Build the Spring Boot application:

```bash
mvn clean install
```

### Step 3: Run the Application

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

Or run the compiled JAR:

```bash
java -jar target/demo-spring-boot-open-telemetry-0.0.1-SNAPSHOT.jar
```

The application will start on **http://localhost:8080**

### Step 4: Verify the Application is Running

Test the health endpoint:

```bash
curl http://localhost:8080/api/tasks/health
```

You should see: `Task API is healthy`

## 🔌 API Endpoints

### Create a Task

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn OpenTelemetry",
    "description": "Study distributed tracing with Spring Boot",
    "status": "TODO"
  }'
```

### Get All Tasks

```bash
curl http://localhost:8080/api/tasks
```

### Get Task by ID

```bash
curl http://localhost:8080/api/tasks/1
```

### Filter Tasks by Status

```bash
curl "http://localhost:8080/api/tasks?status=TODO"
```

Valid status values: `TODO`, `IN_PROGRESS`, `DONE`

### Search Tasks by Title

```bash
curl "http://localhost:8080/api/tasks?search=OpenTelemetry"
```

### Update a Task

```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn OpenTelemetry",
    "description": "Completed the tutorial",
    "status": "DONE"
  }'
```

### Delete a Task

```bash
curl -X DELETE http://localhost:8080/api/tasks/1
```

## 📊 Viewing Traces in Jaeger

### Access Jaeger UI

Open your browser and navigate to:

**http://localhost:16686**

### Finding Your Traces

1. In the **Service** dropdown, select `demo-spring-boot-open-telemetry`
2. Click **Find Traces** to see all traces
3. Click on any trace to view detailed span information

### What You'll See

Each HTTP request creates a trace with multiple spans:

```
HTTP POST /api/tasks
  └── TaskService.createTask
      └── TaskRepository.save
          └── SQL INSERT INTO tasks
```

### Trace Details

- **Span Attributes**: Custom attributes like `task.title`, `task.status`, `task.id`
- **Span Events**: Lifecycle events like "Task created successfully"
- **Timing Information**: Duration of each operation
- **Error Tracking**: Exception details if operations fail
- **SQL Queries**: Full database queries with parameters

### Exploring Metrics

Visit the Spring Boot Actuator metrics endpoint:

```bash
curl http://localhost:8080/actuator/metrics
```

Custom metrics available:
- `tasks.created` - Counter for total tasks created
- `tasks.completed` - Counter for tasks marked as DONE
- `tasks.operation.duration` - Timer for task operations

View a specific metric:

```bash
curl http://localhost:8080/actuator/metrics/tasks.created
```

## 🧠 OpenTelemetry Concepts Demonstrated

### 1. Automatic Instrumentation

The `opentelemetry-spring-boot-starter` automatically instruments:
- **HTTP Requests**: All REST endpoints create spans automatically
- **Database Queries**: JPA/Hibernate queries are traced with full SQL
- **Exceptions**: Errors are captured with stack traces

### 2. Custom Spans with `@WithSpan`

The `TaskService` methods use `@WithSpan` annotations to create custom spans:

```java
@WithSpan("TaskService.createTask")
public Task createTask(Task task) {
    // Business logic
}
```

### 3. Span Attributes

Custom attributes add context to spans:

```java
Span currentSpan = Span.current();
currentSpan.setAttribute("task.title", task.getTitle());
currentSpan.setAttribute("task.status", task.getStatus().toString());
```

### 4. Span Events

Events mark important moments in span lifecycle:

```java
currentSpan.addEvent("Task created successfully");
```

### 5. Custom Metrics

Micrometer metrics are exported to OpenTelemetry:

```java
Counter tasksCreatedCounter = Counter.builder("tasks.created")
    .description("Total number of tasks created")
    .register(meterRegistry);

tasksCreatedCounter.increment();
```

### 6. Trace Context Propagation

Trace IDs automatically propagate through:
- HTTP headers (W3C Trace Context)
- Service method calls
- Database connections
- Logs (MDC integration)

### 7. Structured Logging with Trace Correlation

Logs include trace IDs for correlation:

```
2024-01-15 10:30:45.123  INFO [demo-spring-boot-open-telemetry,1234567890abcdef,fedcba0987654321] Creating new task: Learn OpenTelemetry
```

Format: `[service-name,trace-id,span-id]`

## ⚙️ Configuration

### Key Configuration Properties

The `application.properties` file contains OpenTelemetry configuration:

```properties
# Service identification
otel.service.name=demo-spring-boot-open-telemetry

# Exporters
otel.traces.exporter=otlp
otel.metrics.exporter=otlp
otel.logs.exporter=otlp

# OTLP endpoint (Jaeger)
otel.exporter.otlp.endpoint=http://localhost:4317
otel.exporter.otlp.protocol=grpc

# Sampling (100% for demo - use lower in production)
otel.traces.sampler=always_on
```

### Sampling Strategies

For production, consider these sampling strategies:

- `always_on`: Sample 100% (demo/development)
- `always_off`: Sample 0% (disable tracing)
- `traceidratio`: Sample percentage (e.g., 0.1 for 10%)
- `parentbased_always_on`: Respect parent span decisions

Example for 10% sampling:

```properties
otel.traces.sampler=traceidratio
otel.traces.sampler.arg=0.1
```

### H2 Database Console

Access the H2 console at: **http://localhost:8080/h2-console**

Connection details:
- **JDBC URL**: `jdbc:h2:mem:taskdb`
- **Username**: `sa`
- **Password**: (leave empty)

## 🔧 Troubleshooting

### Issue: Application fails to start with dependency errors

**Solution**: Ensure you're using Java 21. Check with:

```bash
java -version
```

### Issue: Traces not appearing in Jaeger

**Possible causes**:

1. **Jaeger not running**: Verify with `docker ps`
2. **Wrong endpoint**: Check `otel.exporter.otlp.endpoint` in `application.properties`
3. **Firewall blocking**: Ensure ports 4317 and 4318 are accessible

**Debug**: Check application logs for OpenTelemetry export errors

### Issue: "Connection refused" to localhost:4317

**Solution**: Make sure Jaeger is running:

```bash
docker-compose up -d
```

Wait a few seconds for Jaeger to fully start, then restart the Spring Boot app.

### Issue: Custom metrics not appearing

**Solution**: Ensure Micrometer OTLP registry is configured:

```properties
management.metrics.export.otlp.enabled=true
management.metrics.export.otlp.url=http://localhost:4318/v1/metrics
```

### Issue: Logs don't show trace IDs

**Solution**: Ensure logging pattern includes trace context:

```properties
logging.pattern.level=%5p [${spring.application.name:},%X{trace_id},%X{span_id}]
```

### Viewing Application Logs

To see detailed logs including OpenTelemetry information:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--logging.level.io.opentelemetry=DEBUG"
```

## 📚 Learn More

- **OpenTelemetry**: https://opentelemetry.io/
- **OpenTelemetry Java**: https://opentelemetry.io/docs/languages/java/
- **Spring Boot**: https://spring.io/projects/spring-boot
- **Jaeger**: https://www.jaegertracing.io/
- **Micrometer**: https://micrometer.io/

## 🤝 Contributing

This is a demo project for learning purposes. Feel free to fork and experiment!

## 📝 License

This project is open source and available for educational purposes.

---

**Happy Tracing! 🔍**

For questions or issues, please check the troubleshooting section or refer to the OpenTelemetry documentation.

