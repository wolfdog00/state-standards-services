# State Standards Services

## Project Overview

Multi-module Spring Boot microservice that manages educational state standards. Ingests standards from the CASE API into a Neptune graph database, extracts normalized concepts using Claude via AWS Bedrock, and stores results in S3 for downstream OpenSearch indexing and RAG retrieval.

**Jira project:** CLAS (Classmate) — active ticket: [CLAS-4327](https://worldbookit.atlassian.net/browse/CLAS-4327)
**Build doc:** [Standards Type Ahead](https://worldbookit.atlassian.net/wiki/spaces/AR/pages/4743528450)
**Architecture standards:** [Standard Architecture](https://worldbookit.atlassian.net/wiki/spaces/AR/pages/4779868161)

## Module Structure

```
state-standards-services/              # Parent POM
├── state-standards-services-models/   # Shared domain objects (zero dependencies)
├── state-standards-services-api/      # JAX-RS interfaces + API DTOs (depends: models)
├── state-standards-services-persistence/ # Repositories + internal models (depends: models)
├── state-standards-services-service/  # Business logic (depends: api, persistence, models)
└── state-standards-services-app/      # Spring Boot entry point, config, wiring (depends: all)
```

**Dependency direction:** `models → api / persistence → service → app`

New code goes in the module matching its responsibility. Never add persistence concerns to api or vice versa.

## Tech Stack

- **Java 17** / **Spring Boot** (parent: `wbo-spring-starter:2.3`)
- **Apache CXF 4.0.3** with JAX-RS (not Spring MVC)
- **AWS Neptune** via Apache TinkerPop Gremlin 3.6.2
- **AWS S3** (SDK 2.21.0) for file staging and concept outputs
- **AWS Bedrock Runtime** (SDK 2.25.0) for Claude invocations
- **Lombok** for boilerplate reduction
- **Jackson** for JSON serialization
- **Swagger/OpenAPI** (Springfox 1.6.11) for API documentation
- **JUnit 5 + Mockito** for testing

## Build & Run

```bash
# Build all modules
./mvnw clean install

# Build skipping tests
./mvnw clean install -DskipTests

# Run the application (local profile)
./mvnw spring-boot:run -pl state-standards-services-app -Dspring-boot.run.profiles=local

# Run tests
./mvnw test

# Run tests for a specific module
./mvnw test -pl state-standards-services-service
```

## Architecture Conventions

Follow the [Standard Architecture](https://worldbookit.atlassian.net/wiki/spaces/AR/pages/4779868161) for all patterns below.

### Dependency Injection

**No `@Autowired` or `@Component` annotations.** All beans are explicitly defined in `AppConfig.java` using `@Bean` methods. Classes use `@RequiredArgsConstructor` with `final` fields for constructor injection.

```java
// Correct: Explicit bean wiring in AppConfig
@Bean
public SomeService someService(SomeRepository repo, @Value("${config.key}") String value) {
    return new SomeService(repo, value);
}

// Correct: Constructor injection via Lombok
@Slf4j
@RequiredArgsConstructor
public class SomeService {
    private final SomeRepository repository;
    private final String configValue;
}
```

### Layered Architecture

| Layer | Module | Pattern |
|-------|--------|---------|
| API | `api` | JAX-RS **interfaces** only with Swagger annotations. No implementation. |
| Resource | `app` | Implements API interfaces. Delegates to services. No business logic. |
| Service | `service` | Business logic and orchestration. Uses `@Async` for long-running ops. |
| Repository | `persistence` | Data access only (Neptune queries, S3 operations). |
| Config | `app` | `AppConfig.java` wires all beans. `NeptuneConfig.java` for graph DB. |

### Swagger Annotations (Required on all API interfaces and DTOs)

- `@Api` on interface class
- `@ApiOperation` with value, notes, response on every method
- `@ApiResponses` / `@ApiResponse` for all status codes
- `@ApiParam` on all parameters with description, required, example
- `@ApiModel` / `@ApiModelProperty` on all DTOs

### Async Processing

Long-running operations return `202 Accepted` immediately with a job ID. The actual work runs in an `@Async` method with MDC tracking:

```java
// Resource: return immediately
String jobId = service.generateJobId(state);
service.processAsync(jobId, state);
return Response.accepted().entity(response).build();

// Service: async with MDC
@Async
public void processAsync(String jobId, String state) {
    MDC.put("jobId", jobId);
    try { /* work */ } finally { MDC.remove("jobId"); }
}
```

### Logging

- Use `@Slf4j` on every class that logs
- Use MDC `jobId` for all async/background jobs
- Log at method entry/exit for async operations
- Include counts: `log.info("Processed {} items", count)`
- Progress logging every 100 items for bulk operations
- `WARN` for recoverable issues (skipped records), `ERROR` only for processing failures
- Never log credentials or PII

### Lombok Annotations

| Annotation | Use For |
|------------|---------|
| `@Slf4j` | Logger on any class |
| `@Data` | DTOs with getters/setters/equals/hashCode |
| `@Builder` | Complex object construction |
| `@RequiredArgsConstructor` | Constructor injection (services, resources, repositories) |
| `@NoArgsConstructor` / `@AllArgsConstructor` | Needed alongside `@Builder` for Jackson deserialization |

## Key Services & Data Flow

### Standards Import Pipeline
```
CASE API JSON (S3) → StandardsImportService → NeptuneRepository (vertices + edges)
```

### Concept Extraction Pipeline (CLAS-4327)
```
NeptuneRepository (leaf nodes + paths)
  → ConceptExtractionService (orchestrates, substitutes prompt placeholders)
    → StandardsS3Repository (loads prompt template)
    → BedrockService (invokes Claude per standard)
  → StandardsS3Repository (writes concepts-{date}.json to S3)
```

### Query Path
```
GET /{state}/leaves → StandardsQueryService → NeptuneRepository
GET /{state}/leaves/{leafId}/path → StandardsQueryService → NeptuneRepository
```

## Configuration

Spring profiles control environment-specific settings:

| Profile | Neptune | S3 Bucket | Bedrock Model |
|---------|---------|-----------|---------------|
| `local` | localhost:8182 | state-standards-dev | Haiku 3.5 |
| `dev` | non-prod cluster | state-standards-dev | Haiku 3.5 |
| `stage` | non-prod cluster | state-standards-dev | Sonnet 3.5 |
| `prod` | prod cluster | state-standards-prod | Sonnet 3.5 |

Key properties in `application.properties`:
- `cxf.path=/api` — REST base path
- `aws.s3.standards.basePath=case` — S3 folder root
- `concept.extraction.defaultPromptVersion=v1`
- `concept.extraction.batchDelayMs=200` — throttle between Bedrock calls

## Testing Patterns

- **JUnit 5** with `@ExtendWith(MockitoExtension.class)`
- Mock external dependencies (NeptuneRepository, S3, Bedrock)
- Constructor injection makes mocking straightforward
- Tests follow Given-When-Then structure
- Use `@BeforeEach` for setup, `verify()` for mock assertions
- `@SpringBootTest` with `@TestPropertySource` for integration tests

```bash
# Run all tests
./mvnw test

# Run a single test class
./mvnw test -pl state-standards-services-service -Dtest=StandardsImportServiceTest
```

## Error Handling Patterns

- Per-standard errors in concept extraction: log WARN, set `error` field, continue processing
- Infrastructure failures (Neptune unreachable, S3 write fails): propagate RuntimeException, log ERROR
- Async jobs: always wrap in try-catch-finally with MDC cleanup
- Report success/failure counts at job completion

## Important Files

| File | Purpose |
|------|---------|
| `app/.../config/AppConfig.java` | All bean wiring — start here to understand dependencies |
| `app/.../config/NeptuneConfig.java` | Neptune/Gremlin connection setup |
| `app/.../resource/StandardsResource.java` | JAX-RS endpoint implementation |
| `api/.../api/StandardsApi.java` | API contract (JAX-RS interface) |
| `service/.../service/ConceptExtractionService.java` | Concept extraction orchestration |
| `service/.../service/BedrockService.java` | Claude/Bedrock invocation wrapper |
| `persistence/.../repository/NeptuneRepository.java` | Gremlin graph queries |
| `persistence/.../repository/StandardsS3Repository.java` | S3 read/write operations |
| `persistence/src/main/resources/prompts/concept-extraction-v1.txt` | Claude prompt template |

## Common Tasks

### Adding a new API endpoint
1. Add method to `StandardsApi.java` (api module) with full Swagger annotations
2. Add request/response DTOs in `api/.../dto/` with `@ApiModel`/`@ApiModelProperty`
3. Implement in `StandardsResource.java` (app module) — delegate to service
4. Add service method in `service` module
5. Wire any new beans in `AppConfig.java`

### Adding a new repository method
1. Add method to the appropriate repository in `persistence` module
2. For Neptune: use Gremlin traversal API via `GraphTraversalSource`
3. For S3: use `S3Client` with domain-specific method signatures

### Adding a new Spring profile property
1. Add default to `application.properties`
2. Override per environment in `application-{profile}.properties`
3. Inject via `@Value("${property.name}")` in `AppConfig.java` bean methods