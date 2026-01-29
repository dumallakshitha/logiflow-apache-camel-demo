LogiFlow - Enterprise Logistics Integrator
A Production-Grade Integration Pipeline using Apache Camel, Spring Boot, and Kafka.

📖 Overview
LogiFlow is a real-time logistics orchestration engine designed to simulate high-throughput shipment processing. It ingests orders from multiple sources (Kafka Streams, Legacy CSVs), applies dynamic pricing logic, and routes them to persistent storage with enterprise-grade reliability patterns.

This project demonstrates Event-Driven Architecture and Enterprise Integration Patterns (EIPs) without the "spaghetti code" usually associated with integration logic.

🏗 Architecture
The system follows a Hexagonal Architecture approach, decoupling the Core Domain logic from external interfaces (Kafka, Database).

Code snippet

graph LR
subgraph Sources
A[Mobile App] -->|JSON| B(Kafka: mobile-orders)
C[Legacy System] -->|CSV| D(File System)
end

    subgraph "LogiFlow Engine (Camel Context)"
        B --> E{Route Builder}
        D --> E
        
        E -->|Unmarshall| F[DTO: ShipmentRequest]
        F -->|Bean Call| G[Service: Pricing & Logic]
        G -->|Return Entity| H[Entity: ShipmentEntity]
    end

    subgraph Sinks
        H -->|Persist| I[(PostgreSQL)]
        E -.->|Error| J(Dead Letter Topic)
    end

    
    style E fill:#f9f,stroke:#333,stroke-width:2px
🚀 Key Features (The "Why" Behind the Code)
Zero-to-Hero Routing: Complex routing logic handled via Apache Camel DSL, removing boilerplate HTTP/JDBC code.

Resilience First: Implements a Dead Letter Queue (DLQ) pattern. If a message fails processing (e.g., bad JSON), it is offloaded to a separate Kafka topic (dead-letter-topic) to prevent consumer lag.

Separation of Concerns: Strict separation between DTOs (API contracts) and Entities (Database Schema) to ensure contract stability.

Unit Testable Logic: Business logic is isolated in POJO Service beans, making it testable without spinning up the entire Camel runtime.

Infrastructure as Code: Complete docker-compose setup for Kafka, Zookeeper, Kafdrop, and PostgreSQL.

🛠 Tech Stack
Core: Java 17, Spring Boot 3.3

Integration: Apache Camel 4.6 (Kafka, JPA, Jackson, Bindy components)

Messaging: Apache Kafka, Zookeeper

Database: PostgreSQL 15

Tools: Docker, Docker Compose, Lombok, Maven

⚡ Getting Started
Prerequisites
Docker & Docker Compose

Java 17+

Maven

1. Start Infrastructure
   Spin up Kafka, Zookeeper, and Postgres with a single command:

Bash

docker-compose up -d
Wait ~30 seconds for Kafka to elect a leader.

2. Run the Application
   Bash

mvn spring-boot:run
3. Verify Health
   Kafka UI (Kafdrop): Visit http://localhost:9000 to visualize topics.

Database: Connect via JDBC to jdbc:postgresql://localhost:5432/logiflow_db (User: logiflow_user, Pass: password123).