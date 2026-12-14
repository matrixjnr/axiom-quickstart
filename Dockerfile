# Build the distribution outside Docker with `./gradlew installDist` (Docker would otherwise
# need to resolve Axiom from Maven Local or Central), then package the result:
#   ./gradlew installDist && docker build -t axiom-quickstart .
FROM eclipse-temurin:21-jre

WORKDIR /app
COPY build/install/axiom-quickstart/ /app/

# AXIOM_JWT_SECRET is required in any real deployment; PORT and MANAGEMENT_PORT are optional.
ENV AXIOM_JWT_SECRET=""

EXPOSE 8080 9090
ENTRYPOINT ["/app/bin/axiom-quickstart"]
