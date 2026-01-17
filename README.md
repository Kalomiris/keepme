# Notes API (Spring Boot)

Small REST API to create, read, update and delete notes.

This repository can run in two ways:
- H2 (default, development): run locally with Maven
- Postgres + Docker Compose: run app and Postgres together via Docker

Docker Compose (app + Postgres)
1. Build and run both services:
   ```bash
docker-compose up --build
   ```
   This will:
   - build a Docker image for the Spring Boot app (multi-stage using Maven)
   - start a Postgres container initialized with:
     - DB: `notesdb`
     - USER: `notes_user`
     - PASSWORD: `notes_pass`
   - start the app and activate the `postgres` Spring profile (so the app connects to the Postgres container)

2. Access the API and docs:
   - API base: http://localhost:8080/api/notes
   - Swagger UI: http://localhost:8080/swagger-ui/index.html
   - OpenAPI JSON: http://localhost:8080/v3/api-docs

3. Stop and remove containers:
   ```bash
docker-compose down -v
   ```

Notes
- The Dockerfile uses a multi-stage build to compile with Maven and produce a small runtime image.
- The app service sets `SPRING_PROFILES_ACTIVE=postgres` so Spring Boot reads `application-postgres.properties` and connects to Postgres.
- The Postgres data is persisted in a named Docker volume `notes-db-data`. To remove data, run `docker-compose down -v`.
- For production, consider:
  - setting up proper secrets management for DB credentials,
  - using a managed database,
  - adding health checks and readiness probes,
  - configuring JVM memory options and logging/monitoring.

If you'd like, I can next:
- Add a Docker healthcheck for the app that waits for DB readiness,
- Add a small wait-for script so the app only starts when Postgres is ready,
- Push a sample GitHub Actions workflow to build and publish the image.