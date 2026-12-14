# Axiom Quickstart

A complete Axiom starter you can copy for a new API: layered code, JWT security, validation, a real H2 database, OpenAPI, health and metrics. Use it as a GitHub template ("Use this template") or clone it.

Built with [Axiom](https://github.com/matrixjnr/axiom) · [axiom.jsgalactic.com](https://axiom.jsgalactic.com).

## What is included

```
src/main/java/example/quickstart/
  QuickstartApplication.java        main: environment configuration, H2 pool, listener
  config/ApplicationConfig.java     composition root: schema, JDBC gate, security, controllers, OpenAPI
  domain/Note.java                  persistent entity with a builder
  dto/NewNoteRequest.java           request record with a builder
  dto/NoteResponse.java             response record with a builder
  repository/NoteRepository.java    persistence interface
  repository/JdbcNoteRepository.java  JDBC implementation (the only SQL)
  service/NoteService.java          business rules and validation, no HTTP types
  security/JwtSecurity.java         Bearer-token auth via axiom-security-jwt
  security/DevTokens.java           demo HS256 token issuer (replace with your IdP)
  web/AuthController.java           POST /auth/token
  web/NoteController.java           CRUD routes with roles
src/test/java/example/quickstart/
  service/NoteServiceTest.java      service rules against real H2
  NotesApiTest.java                 assembled app through TestClient: 401, roles, CRUD, 422
```

## Requirements

JDK 21. Until Axiom 0.1.0 is on Maven Central, install it locally:

```sh
git clone https://github.com/matrixjnr/axiom.git ../axiom
cd ../axiom && ./gradlew publishToMavenLocal && cd -
```

## Run and test

```sh
./gradlew test
./gradlew run
```

The app listens on `http://127.0.0.1:8080`; the management port (health and metrics) is printed at startup. Configuration comes from the environment:

| Variable | Meaning |
| --- | --- |
| `AXIOM_JWT_SECRET` | HS256 secret, at least 32 bytes (a dev default exists; always set it outside dev) |

## Try it

```sh
# Get a token (demo accounts: reader/read-dev, admin/admin-dev)
curl -H 'Content-Type: application/json' \
  -d '{"username":"reader","password":"read-dev"}' http://127.0.0.1:8080/auth/token

# Use it
curl -H "Authorization: Bearer <token>" http://127.0.0.1:8080/notes
curl -H "Authorization: Bearer <token>" -H 'Content-Type: application/json' \
  -d '{"title":"First","text":"hello"}' http://127.0.0.1:8080/notes
```

The OpenAPI document is at `/openapi.json`, Swagger UI at `/docs`.

## Deploying

The application is a plain JVM process: build the distribution with `./gradlew installDist`
and run `build/install/axiom-quickstart/bin/axiom-quickstart`. `Dockerfile` packages that
distribution (Docker was not available where it was written, so the image build is
unverified), and `deploy/kubernetes.yaml` shows health probes on the management port,
resource limits and a graceful termination window.

| Variable | Meaning |
| --- | --- |
| `PORT` | API port, 8080 by default |
| `MANAGEMENT_PORT` | Health and metrics port; 0 (allocated) by default |
| `AXIOM_JWT_SECRET` | HS256 secret, at least 32 bytes |
| `MANAGEMENT_TOKEN` | When set, `/metrics` requires it as a bearer token (health probes stay open) |

Keep the management port private: it serves unauthenticated health and metrics by design.
Axiom's production guide in the framework repository covers TLS, proxies, capacity and the
versioning policy in more detail.

## Replacing the demo parts

- **Database:** swap `QuickstartApplication.dataSource()` for your `DataSource` (Axiom never owns the pool) and add migrations.
- **Identity:** replace `DevTokens` and `AuthController` with your identity provider; keep `JwtSecurity` and point it at your issuer/audience or a `JwksSource`.
- **Config:** read environment variables in `main` and pass typed values down; Axiom has no configuration file format by design.

See the guides at [Observer Zero](https://observer-zero.jonnyeinstein.workers.dev/guides) for a walkthrough of each layer.
