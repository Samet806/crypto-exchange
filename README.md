# Crypto Exchange Backend

A distributed crypto exchange backend built with **Spring Boot**, **Go**, **Kafka**, **gRPC**, and **Docker** using microservice architecture principles.

---

## Tech Stack

### Backend

- Java 21
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- Go + Gin

### Communication

- REST API
- gRPC
- Apache Kafka

### Infrastructure

- PostgreSQL
- Redis
- Docker
- Docker Compose

### Other

- MapStruct
- Maven
- Microservice Architecture

---

## Architecture

The system is built using multiple independent services.

### Services

| Service              | Description                                |
| -------------------- | ------------------------------------------ |
| api-gateway          | JWT authentication, reverse proxy, routing |
| user-service         | User management & authentication           |
| wallet-service       | Wallet and balance management              |
| order-service        | Order creation and management              |
| trade-service        | Trade processing                           |
| matching-engine      | Buy/Sell order matching engine             |
| notification-service | Notification processing                    |

---

## Internal Communication

### REST

Used externally through the API Gateway.

### Kafka

Used for asynchronous event-driven communication.

### gRPC

Used for high-performance internal communication.

Current gRPC communication:

- order-service ↔ matching-engine
- order-service ↔ wallet-service

---

## Project Structure

```bash
crypto-exchange/
├── services/
│   ├── api-gateway/
│   ├── matching-engine/
│   ├── notification-service/
│   ├── order-service/
│   ├── trade-service/
│   ├── user-service/
│   └── wallet-service/
├── docker-compose.yml
├── .env
└── README.md
```

---

## Getting Started

### Requirements

- Docker
- Docker Compose

---

### 1. Clone the repository

```bash
git clone https://github.com/yourusername/crypto-exchange.git
cd crypto-exchange
```

---

### 2. Create `.env` file

```env
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
POSTGRES_DB=crypto_exchange

JWT_SECRET=your_jwt_secret

REDIS_HOST=redis
REDIS_PORT=6379

KAFKA_BROKER=kafka:9092
```

---

### 3. Run project

```bash
docker compose up --build
```

---

## API Gateway

All external requests pass through the API Gateway.

### Example Routes

| Endpoint     | Description       |
| ------------ | ----------------- |
| /api/users   | User operations   |
| /api/orders  | Order operations  |
| /api/wallets | Wallet operations |
| /api/trades  | Trade operations  |

JWT access tokens are verified inside the API Gateway before forwarding requests to internal services.

---

## Features

- JWT-based authentication
- Reverse proxy API Gateway
- gRPC internal communication
- Kafka event-driven architecture
- Redis caching
- Dockerized infrastructure
- Pagination support
- Distributed microservices
- Clean architecture principles

---

## Planned Improvements

- WebSocket support
- Real-time order book
- Market price streaming
- Advanced matching algorithms
- Rate limiting
- Monitoring & observability

---

## License

MIT
