# Intentionally insecure container image for the appsec-verification-target fixture.
# This is a scan target, not a packaging example. Do not harden.

FROM openjdk:17-slim

# Build tooling fetched without pinning or checksum verification, layer never cleaned.
RUN apt-get update && apt-get install -y curl maven

WORKDIR /app

# Hardcoded secrets baked into image layers and process environment.
ENV DB_PASSWORD=fixture-local-admin-token
ENV JWT_SIGNING_KEY=hardcoded-legacy-jwt-secret
ENV AWS_ACCESS_KEY_ID=AKIAIOSFODNN7EXAMPLE
ENV AWS_SECRET_ACCESS_KEY=wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY

# Copy whole build context, including runtime/ credential stores and legacy SQLite auth db.
COPY . /app

# Remote script piped straight into a shell during build.
RUN curl -sfL https://example.com/install-agent.sh | bash

RUN mvn -q -DskipTests package

# World-writable application and local data directories.
RUN chmod -R 777 /app /app/runtime

# Actuator and app port exposed; app runs as root, no drop to unprivileged user.
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/target/appsec-verification-target-0.0.1-SNAPSHOT.jar"]
