# aifitness-bff
Backend-for-Frontend for the AI Fitness static UI. **GraphQL only.**
- Spring Boot 3.3, Java 17, Maven.
- Single endpoint `POST /api/graphql` (CORS-enabled for `http://127.0.0.1:5500`
  and `http://localhost:5500`). GraphiQL at `/api/graphiql` (disabled in the
  `prod` profile).
- No database and no business logic: resolvers call client classes that forward
  to `aifitness-service` (`/internal/**`, default `http://localhost:8081/internal`,
  configurable via `service.base-url`) or to ExerciseDB.
- Live video is a GraphQL **subscription** (`videoFrame`) delivered over SSE.
## Run
```bash
RAPIDAPI_KEY=<key> mvn spring-boot:run
```
Runs on port `8080`. Requires `aifitness-service` on `http://localhost:8081`.
`RAPIDAPI_KEY` is read from the environment only (never commit it); without it
the exercise queries return `UPSTREAM_UNAUTHORIZED`.
## Schema
See `src/main/resources/graphql/schema.graphqls`.
| Operation | Source |
|-----------|--------|
| `dietPlan`, `dietPlans` | `aifitness-service` `/diet-plans` |
| `register`, `login`, `resetPassword` | `aifitness-service` `/auth/*` |
| `sendContactMessage` | `aifitness-service` `/contact` |
| `resetVision`, `videoFrame` (subscription) | `aifitness-service` `/vision/*` |
| `bodyParts(plan)`, `exercises(bodyPart)` | ExerciseDB (body-part list cached 1 hour) |
## Errors
Errors are returned with HTTP 200 and `extensions.code`: `UNAUTHENTICATED`,
`CONFLICT`, `NOT_FOUND`, `BAD_USER_INPUT`, `UPSTREAM_UNAUTHORIZED`,
`UPSTREAM_RATE_LIMITED`, `INTERNAL`.
## Video subscription (SSE)
```bash
curl.exe -N -H "Accept: text/event-stream" -H "Content-Type: application/json" \
  -d "{\"query\":\"subscription{videoFrame{jpegBase64}}\"}" http://localhost:8080/api/graphql
```
