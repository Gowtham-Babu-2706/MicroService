# RepoSpec API Gateway

The API Gateway is the single public entry point for RepoSpec's backend.

## Local routes

| Public path | Local destination |
| --- | --- |
| `/api/v1/auth/**` | `http://localhost:8081` |
| `/api/v1/github/**` | `http://localhost:8082` |
| `/api/v1/repositories/**` | `http://localhost:8083` |
| `/api/v1/community/**` | `http://localhost:8084` |

Change a destination without editing code by setting its matching environment variable, such as `GITHUB_SERVICE_URL`.

## Run locally

```bash
mvn spring-boot:run
```

The health endpoint is available at `http://localhost:8080/actuator/health`.
