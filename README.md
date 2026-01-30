LogiFlow - Enterprise Logistics Integrator
A Production-Grade Integration Pipeline using Apache Camel, Spring Boot, and Kafka.

📖 Overview
LogiFlow is a real-time logistics orchestration engine designed to mimic a complex enterprise environment. It ingests orders from high-throughput streams (Kafka) and legacy batches (CSV), prevents duplicate processing, dynamically calculates shipping rates by querying multiple external APIs in parallel, and provides resilience against system failures.

This project demonstrates Event-Driven Architecture and Enterprise Integration Patterns (EIPs) without the "spaghetti code" usually associated with integration logic.

🏗 Architecture
The system follows a pipeline architecture, utilizing Camel's routing engine to glue disparate systems together.

Code snippet

graph TD
subgraph "Inputs"
A[Mobile App] -->|JSON| B(Kafka: mobile-orders)
C[Legacy System] -->|CSV| D(File: data/inbox)
end

    subgraph "LogiFlow Engine (Apache Camel)"
        B --> E{Normalization}
        D -->|Splitter EIP| E
        
        E -->|Idempotent Consumer| F[Duplicate Check]
        F --> G[Enrichment]
        
        subgraph "Pricing Circuit Breaker"
            G -->|Multicast EIP| H[Call FastCourier API]
            G -->|Multicast EIP| I[Call CheapLogistics API]
            H & I -->|Aggregator| J[Select Lowest Price]
        end
        
        J --> K[Service: Finalize Order]
    end

    subgraph "Outputs"
        K -->|Persist| L[(PostgreSQL)]
        K -->|Metrics| M(Micrometer / Prometheus)
        E -.->|Error| N(Dead Letter Topic)
    end
    
    style G fill:#f9f,stroke:#333,stroke-width:2px
🚀 Key Features (The "Senior" Skills)
Diverse Ingestion:

Real-time: Consumes JSON events from Kafka.

Batch: Uses the Splitter EIP to process large CSV files line-by-line.

Transactional Safety: Implements the Idempotent Consumer EIP to ensure the same Order ID is never processed twice, even if Kafka redelivers it.

Resilient Pricing Engine:

Multicast & Aggregation: Queries two mock external APIs in parallel and selects the cheapest quote.

Circuit Breaker: Uses Resilience4j to detect failures. If external APIs are down or slow, it gracefully falls back to a default rate.

Observability: Integrated Micrometer to track metrics (e.g., db_save_latency, orders_received).

Error Handling: "Fail-safe" design using a Dead Letter Channel (DLQ) to offload bad messages without blocking the queue.

🛠 Tech Stack
Core: Java 17, Spring Boot 3.3

Integration: Apache Camel 4.6 (Kafka, JPA, Jackson, Bindy, Servlet, Resilience4j)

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

🧪 How to Test
Test 1: Real-Time Kafka Ingestion
Send a JSON message to the mobile-orders topic.

Using CLI:

Bash

docker exec -it logiflow-integrator-kafka-1 kafka-console-producer --broker-list localhost:9092 --topic mobile-orders
Payload:

JSON

{"orderId":"ORD-101", "sourceSystem":"APP", "pickupAddress":{"city":"Berlin"}, "deliveryAddress":{"city":"Munich", "country":"Germany"}, "weightKg":5.0, "expedited":false}
Test 2: Legacy CSV Batch
Create a file named orders.csv inside the data/inbox folder (create folder if missing).

Content:

Code snippet

orderId,city,country,weight
ORD-CSV-01,Paris,France,10.5
ORD-CSV-02,London,UK,2.0
Observation: The file will disappear (moved to .done), and logs will show 2 new orders processed.

Test 3: Idempotency Check
Resend the exact same JSON from Test 1. Observation: You will see the log "Processing Order: ORD-101", but NO "Saved to Database" log. The system correctly identifies it as a duplicate and skips persistence.

Test 4: Circuit Breaker Fallback
The "CheapLogistics" mock has a random delay/failure simulation. Send 10 messages rapidly. Eventually, one will trigger the timeout. Observation: Logs will show ⚠️ Pricing APIs down. Using fallback. and the price will default to 50.00.

📂 Project Structure
Bash

src/main/java/com/logiflow
├── config       # App Configuration
├── entity       # Database Entities (JPA)
├── model        # DTOs / POJOs
├── route        # Camel Route Builders (The "Pipes")
└── service      # Business Logic & Aggregation Strategies