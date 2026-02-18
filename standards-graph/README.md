# Standards Graph Service - CLAS-4213

Spring Boot REST service that imports educational standards from S3 into Amazon Neptune and provides endpoints to query the graph hierarchy.

## Architecture

Follows Standard Architecture patterns:
- **Apache CXF with JAX-RS** — annotations on interfaces, not implementations
- **Layered architecture** — API → Resource → Service → Repository
- **No @Autowired** — all beans defined in @Configuration class
- **Lombok** — @Slf4j, @RequiredArgsConstructor, @Data, @Builder
- **MDC logging** — all log entries include jobId

## Endpoints

### 1. POST /api/standards/import
Import standards from S3 to Neptune

**Request:**
```json
{
  "state": "georgia"
}
```

**Response (202 Accepted):**
```json
{
  "jobId": "import-georgia-1234567890",
  "status": "processing",
  "message": "Import started for state: georgia",
  "state": "georgia"
}
```

Reads `CFItems.json` and `CFAssociations.json` from S3 path: `state-standards/case/{state}/incoming/`

### 2. GET /api/standards/{state}/leaves
Get all leaf nodes (standards with no children) for a state

**Response:**
```json
{
  "state": "georgia",
  "count": 150,
  "leaves": [
    {
      "id": "abc-123",
      "code": "ELAGSE1.1",
      "description": "Demonstrate understanding...",
      "type": "Standard",
      "grades": ["1"]
    }
  ]
}
```

### 3. GET /api/standards/{state}/leaves/{leafId}/path
Get the full hierarchy path from root to the leaf node

**Response:**
```json
{
  "state": "georgia",
  "leafId": "abc-123",
  "path": [
    {
      "id": "abc-123",
      "code": "ELAGSE1.1",
      "description": "Standard",
      "type": "Standard",
      "grades": ["1"]
    },
    {
      "id": "parent-123",
      "code": "ELAGSE1",
      "description": "Grade 1 ELA",
      "type": "Strand",
      "grades": ["1"]
    }
  ],
  "flatPath": "ELAGSE1.1 > ELAGSE1"
}
```

## Configuration

Required environment variables:
- `AWS_ACCESS_KEY_ID` — AWS access key
- `AWS_SECRET_ACCESS_KEY` — AWS secret key
- `S3_BUCKET` — S3 bucket name

## Neptune Configuration

- **Endpoint:** db-neptune-1-instance-1.ck3fxfz8dr1x.us-east-1.neptune.amazonaws.com
- **Port:** 8182
- **Region:** us-east-1
- **Auth:** IAM SigV4

## Data Model

**Vertex (label: "standard"):**
- id (CFItem.identifier)
- uri (CFItem.uri)
- code (CFItem.humanCodingScheme)
- description (CFItem.fullStatement)
- type (CFItem.CFItemType)
- grades (CFItem.educationLevel)
- state (from request)
- lastChangeDateTime (CFItem.lastChangeDateTime)

**Edge (label: "isChildOf"):**
- Direction: child → parent
- from = originNodeURI.identifier (child)
- to = destinationNodeURI.identifier (parent)
- Properties: id, type, sequence

## Building and Running

```bash
# Build
./mvnw clean install

# Run
./mvnw spring-boot:run -pl standards-graph

# Run with environment variables
export AWS_ACCESS_KEY_ID=your-key
export AWS_SECRET_ACCESS_KEY=your-secret
export S3_BUCKET=your-bucket
./mvnw spring-boot:run -pl standards-graph
```

## Testing

```bash
./mvnw test -pl standards-graph
```

## Key Features

- **Idempotent imports** — Deletes existing state data before re-importing
- **Async processing** — Import returns 202 immediately, processes in background
- **MDC logging** — All async job logs include jobId for traceability
- **Error handling** — Logs orphaned associations as warnings, continues processing
- **Gremlin queries** — Native graph traversal for efficient hierarchy navigation