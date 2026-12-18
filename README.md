# Home Repair Service Hub (Lab 02)

Spring Boot 3 (Java 17) REST API for managing **CustomerProfile** and **RepairRequest** resources backed by PostgreSQL and Spring Data JPA.

## Project File Tree

```text
.
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
├── pom.xml
├── postman/
│   └── lab02.postman_collection.json
├── README.md
└── src/
    ├── main/
    │   ├── java/edu/sst/homerepairservicehub/
    │   │   ├── HomeRepairServiceHubApplication.java
    │   │   ├── controller/
    │   │   │   ├── CustomerProfileController.java
    │   │   │   └── RepairRequestController.java
    │   │   ├── dto/
    │   │   │   ├── CustomerProfileCreateRequest.java
    │   │   │   ├── CustomerProfilePatchRequest.java
    │   │   │   ├── CustomerProfileReplaceRequest.java
    │   │   │   ├── CustomerProfileResponse.java
    │   │   │   ├── RepairRequestCreateRequest.java
    │   │   │   ├── RepairRequestPatchRequest.java
    │   │   │   ├── RepairRequestReplaceRequest.java
    │   │   │   └── RepairRequestResponse.java
    │   │   ├── entity/
    │   │   │   ├── CustomerProfile.java
    │   │   │   └── RepairRequest.java
    │   │   ├── repository/
    │   │   │   ├── CustomerProfileRepository.java
    │   │   │   └── RepairRequestRepository.java
    │   │   └── service/
    │   │       ├── CustomerProfileService.java
    │   │       └── RepairRequestService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/edu/sst/homerepairservicehub/
        │   ├── HomeRepairServiceHubIntegrationTest.java
        │   └── PersistenceAcrossRestartTest.java
        └── resources/
            └── application-test.properties
```

## Setup & Database Instructions

### 1. Start PostgreSQL

```bash
docker compose up -d
```

`docker-compose.yml` starts PostgreSQL 16 (`homerepair-postgres`) with a named volume `homerepair_pgdata` so data survives container and application restarts.

### 2. Environment Variables (with Defaults)

`src/main/resources/application.properties` reads configuration from environment variables with local defaults:

| Variable | Default |
| --- | --- |
| `SERVER_PORT` | `8080` |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/homerepair` |
| `SPRING_DATASOURCE_USERNAME` | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` |

`spring.jpa.hibernate.ddl-auto=update` is enabled so schema updates apply automatically without dropping existing data.

### 3. Run the Application

```bash
# Using Maven (if installed)
mvn spring-boot:run

# Or using the included Maven Wrapper (Windows / macOS / Linux)
./mvnw spring-boot:run
```

## DTO Design & PATCH `null` Rule

- **Never expose JPA entities**: All controllers accept and return immutable Java 17 `record` DTOs (`*CreateRequest`, `*ReplaceRequest`, `*PatchRequest`, `*Response`).
- **Create & Replace (`POST` / `PUT`)**: Carry the full editable state with Bean Validation (`@NotBlank`, `@Email`, `@NotNull`). `RepairRequest` create/replace also require `customerId`.
- **Partial Update (`PATCH`) — `null` Rule**: All fields in `CustomerProfilePatchRequest` and `RepairRequestPatchRequest` are optional. Only non-null fields are applied; **an explicit `null` is treated as "not supplied" and leaves the stored value unchanged**. Supplying a non-null blank string (e.g. `""` or `"   "`) still fails validation with `400 Bad Request`.
- **Errors**: Raised with `ResponseStatusException` (`400`, `404`, `409`) without a global `@ControllerAdvice`.

## Endpoint Examples (`curl`)

### Customer Profiles (`/api/profiles`)

```bash
# Create profile (201)
curl -i -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sam Patel",
    "email": "sam@example.test",
    "description": "Customer in North District",
    "areaTags": ["north-district"]
  }'

# List all profiles (200)
curl -i http://localhost:8080/api/profiles

# Get profile by ID (200)
curl -i http://localhost:8080/api/profiles/1

# Replace profile (200)
curl -i -X PUT http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sam Patel",
    "email": "sam@example.test",
    "description": "Customer in North District (updated)",
    "areaTags": ["north-district", "central"]
  }'

# Patch profile - updates only name; null fields stay unchanged (200)
curl -i -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{"name": "Samuel Patel", "email": null, "description": null}'

# Search profiles by tag (case-insensitive, 200)
curl -i "http://localhost:8080/api/profiles/search?tag=NORTH-DISTRICT"
```

### Repair Requests (`/api/listings`)

```bash
# Create listing under Sam Patel's profile (201)
curl -i -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Leaking kitchen tap",
    "description": "Kitchen tap leaks at the base",
    "categoryTags": ["plumbing"],
    "customerId": 1
  }'

# List all listings (200)
curl -i http://localhost:8080/api/listings

# Get listing by ID (200)
curl -i http://localhost:8080/api/listings/1

# Replace listing (200)
curl -i -X PUT http://localhost:8080/api/listings/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Leaking kitchen tap (urgent)",
    "description": "Kitchen tap leaks at the base when opened",
    "categoryTags": ["plumbing", "kitchen"],
    "customerId": 1
  }'

# Patch listing (200)
curl -i -X PATCH http://localhost:8080/api/listings/1 \
  -H "Content-Type: application/json" \
  -d '{"title": "Leaking kitchen mixer tap", "description": null}'

# Search listings by tag - mixed case (200)
curl -i "http://localhost:8080/api/listings/search?tag=PLUMBING"

# Fetch listings by owner (200)
curl -i http://localhost:8080/api/listings/by-owner/1
```

## Postman Collection

Import [`postman/lab02.postman_collection.json`](postman/lab02.postman_collection.json) into Postman. It covers create, list, get, PUT, PATCH, tag search (exact, mixed-case, empty array, blank tag `400`), `404` missing records/unknown owner, `409` duplicate email, and `by-owner` for existing and unknown owners.

## Verification Results

All checks were executed via `./mvnw.cmd test` using Spring Boot MockMvc integration tests:
- `HomeRepairServiceHubIntegrationTest`: creates `Sam Patel` (`sam@example.test`, `north-district`) and `Leaking kitchen tap` (`plumbing`), verifies list/get, exact and mixed-case tag search (`PLUMBING`, `NORTH-DISTRICT`), empty search (`[]`), `by-owner/{ownerId}`, `PUT`, `PATCH` with explicit `null` preservation, `400` validation & blank/missing search tag, `404` missing records & unknown owner, and `409` case-insensitive duplicate email on create/replace/patch.
- `PersistenceAcrossRestartTest`: uses a file-backed H2 database in PostgreSQL mode (`ddl-auto=update`), creates `Sam Patel` and `Leaking kitchen tap`, restarts the Spring application context via `@DirtiesContext`, and confirms both records persist and are readable after restart.

> **Environment Note**: Docker and PostgreSQL were not installed on the build host, so `HomeRepairServiceHubIntegrationTest` and `PersistenceAcrossRestartTest` ran against H2 (`MODE=PostgreSQL`) rather than a live PostgreSQL container.

Observed output from `.\mvnw.cmd test`:

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running edu.sst.homerepairservicehub.HomeRepairServiceHubIntegrationTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 10.62 s -- in edu.sst.homerepairservicehub.HomeRepairServiceHubIntegrationTest
[INFO] Running edu.sst.homerepairservicehub.PersistenceAcrossRestartTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 9.374 s -- in edu.sst.homerepairservicehub.PersistenceAcrossRestartTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```
