# Project Context: RescueRail API

## Overview
RescueRail API is the cloud-native REST backend data layer for a food-rescue platform. It ingests reduced-price food data from supermarkets, manages inventory, tracks markdown events (price drops), and persists user subscriptions for real-time alert matching.

## Stack & Tooling
- **Language:** Java 21 (Spring Boot 3.x)
- **Database:** PostgreSQL (H2 for fast local testing, Testcontainers for integration tests)
- **Containerization & CI/CD:** Docker, docker-compose, GitHub Actions
- **Documentation & Testing:** OpenAPI/Swagger, JUnit 5, Mockito, Testcontainers

## Domain Entities & Schema Design
- **Store:** Stores physical locations (`id`, `name`, `latitude`, `longitude`, `createdAt`).
- **InventoryItem:** Specific surplus products (`id`, `storeId`, `title`, `category`, `originalPrice`, `discountedPrice`, `status`, `version`).
- **MarkdownEvent:** Logged price-drop events (`id`, `inventoryItem`, `storeId`, `oldPrice`, `newPrice`, `timestamp`).
- **Subscription:** User alert watchlists (`id`, `userEmail`, `lat`, `lng`, `radiusKm`, `maxPrice`, `query`, `createdAt`).
- **RescueOrder:** Transactional reservations (`id`, `inventoryItem`, `quantity`, `totalPrice`, `customerEmail`, `createdAt`).

## Endpoints Roadmap
- `GET /api/v1/deals/nearby?lat=&lng=&radiusKm=&maxPrice=` — Query nearby reduced-price food.
- `GET /api/v1/markdown-events?storeId=&since=` — Query recent price-drop events.
- `POST /api/v1/subscriptions` — Create user alert watchlists.
- `POST /api/v1/rescue/reserve` — Lock stock & execute order reservations.

## Core Architecture & Engineering Constraints
- **Layered Design:** Strict separation of concerns (Controllers -> Services -> Repositories -> Entities).
- **Concurrency Control (Critical):** High-volume stock dumps during store closing hours require optimistic locking (`@Version`) on `InventoryItem` entities to prevent race conditions and overselling.
- **Transactional Integrity:** Core state transitions and reservations must run inside `@Transactional` boundaries.
- **API Standards:** Restful JSON API with Spring 3 native `ProblemDetail` (RFC 7807) standard for clear error responses.
- **Validation:** Enforce Jakarta Validation (`@NotNull`, `@Min`, `@Valid`) on incoming requests.

## Integration & Compatibility: Markdown Engine (C++20)
RescueRail API serves as the **System of Record**, designed to pair directly with a low-latency **Markdown Engine** written in C++20.

**Design Implications for Copilot Code Generation:**
- **Strict UUID Usage:** Primary keys must use `UUID` for global entity identification across systems.
- **Clean Event Schema:** Design `MarkdownEvent` records with explicit timestamping and flat data fields to allow seamless JSON streaming, database CDC (Change Data Capture), or IPC message passing to the C++ engine.
- **Matching Compatibility:** Ensure geospatial fields (`latitude`, `longitude`) and filter criteria (`maxPrice`, `radiusKm`) on `Subscription` entities directly match the C++ matching engine's expected input schemas.