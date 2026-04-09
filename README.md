# Real-Time Log Monitoring System

Kafka + Redis + Spring Boot — stream, filter, and display critical logs in real time.

## Architecture

```
┌──────────────┐    Kafka "logs"    ┌──────────────┐        ┌───────┐
│ log-producer │ ──────────────────▶│ log-consumer │───────▶│ Redis │
│  (simulator) │    topic (3 part.) │  (filter)    │        └───┬───┘
└──────────────┘                    └──────┬───────┘            │
                                           │                    │
                                    REST API + Dashboard ◀──────┘
                                    http://localhost:8081
```

## Prerequisites

- **Java 17+**
- **Maven 3.9+**
- **Docker & Docker Compose**

## Quick Start

### 1. Start infrastructure

```bash
docker compose up -d
```

### 2. Build the project

```bash
mvn clean install
```

### 3. Run the producer (simulates log events)

```bash
mvn -pl log-producer spring-boot:run
```

### 4. Run the consumer (filters + dashboard)

In a second terminal:

```bash
mvn -pl log-consumer spring-boot:run
```

### 5. Open the dashboard

Open [http://localhost:8081](http://localhost:8081) in your browser.

API endpoints:
- `GET /api/v1/logs/critical?limit=50` — latest critical logs
- `GET /api/v1/logs/stats` — error counts per service

## Project Structure

```
log-monitoring-system/
├── docker-compose.yml          # Kafka (KRaft) + Redis
├── pom.xml                     # Parent POM
├── log-common/                 # Shared domain model
│   └── domain/
│       ├── LogEvent.java       # Immutable value object (record)
│       └── LogLevel.java       # DEBUG → CRITICAL enum
├── log-producer/               # Kafka publisher + simulator
│   ├── application/            # Port: LogEventPublisher
│   ├── infrastructure/kafka/   # Adapter: KafkaLogEventPublisher
│   └── simulation/             # Driving adapter: LogSimulationRunner
└── log-consumer/               # Kafka listener + Redis store + REST
    ├── application/            # Port: CriticalLogRepository, LogFilterService
    ├── infrastructure/kafka/   # Adapter: KafkaLogEventConsumer
    ├── infrastructure/redis/   # Adapter: RedisCriticalLogRepository
    └── web/                    # REST controller + static dashboard
```

## Key Kafka Concepts Covered

| Concept       | Where                                              |
|---------------|----------------------------------------------------|
| **Topic**     | `logs` — auto-created with 3 partitions            |
| **Producer**  | `KafkaLogEventPublisher` sends keyed JSON messages |
| **Consumer**  | `KafkaLogEventConsumer` in group `log-monitor-group` |
| **Partition**  | Keyed by `serviceName` → same service, same partition |
| **Offset**    | `auto-offset-reset: earliest` in consumer config   |

