# RescueRail API

[![CI](https://github.com/Mhmiah8/rescue-rail-api/actions/workflows/ci.yml/badge.svg)](https://github.com/Mhmiah8/rescue-rail-api/actions/workflows/ci.yml)

Cloud-native REST API for reduced-price food data. Stores supermarkets, food items, markdown (price drop) events, users, and subscriptions.

## Real-world use case

Supermarkets reduce prices on food nearing expiry, but there's no easy way to know when and where. RescueRail is the data layer for a food-rescue platform: it stores markdown events as they happen, and lets users subscribe to alerts ("chicken under £3 within 2km").

## Stack

- Java 21 + Spring Boot 3
- PostgreSQL
- Docker + docker-compose
- GitHub Actions CI (build and tests on every push and pull request)
- JUnit 5 + Testcontainers
- OpenAPI / Swagger

## Status

🚧 In development — core API being built.

## Endpoints (planned)

- `GET /deals/nearby?lat=&lng=&radiusKm=&maxPrice=` — nearby reduced-price food
- `GET /markdown-events?storeId=&since=` — recent price drops
- `POST /subscriptions` — create alert watchlist

## Getting Started

### Prerequisites
- JDK 21+
- Maven 3.8+

### Build & Test
```bash
# Run unit and integration tests
mvn clean verify

# Start the application
mvn spring-boot:run
```
