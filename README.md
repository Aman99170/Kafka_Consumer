📌 Project Name

Excel Processing Consumer Service

📖 Overview

This service consumes Excel chunks from Kafka and performs:

Master data validation (State–Region)

Redis-based caching per job

Success & failure tracking

Error report generation

🏗️ Tech Stack

Spring Boot

Apache Kafka

Redis

Spring Data JPA

MySQL

Apache POI

Docker

🧩 Responsibilities

Consume Excel chunk messages

Validate records

Cache master data per job

Store failed records

Update job status

Generate downloadable reports


🧠 Caching Strategy (Important)

Master data cached per Job ID

Redis keys:

job:{jobId}:masters
job:{jobId}:state
job:{jobId}:region


Cache TTL: 2 hours

📊 Validation Rules

State exists

Region exists

State–Region mapping is correct


▶️ How to Run
mvn clean install
mvn spring-boot:run


🚀 Future Enhancements

Parallel consumers

Dead-letter topic

Metrics & monitoring

Batch-level retry

👨‍💻 Author

Aman Singh
