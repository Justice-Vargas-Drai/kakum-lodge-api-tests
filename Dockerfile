# Runs the API test suite with a fixed Java and Maven version.
FROM maven:3.9.16-eclipse-temurin-21

WORKDIR /suite

# Dependencies change rarely, so they get their own cached layer
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src

# A failing test makes Maven, and so the container, exit with a non-zero code
ENTRYPOINT ["mvn", "-B", "test"]

# The API on the host machine; pass another -Dapi.baseUri to docker run to replace it
CMD ["-Dapi.baseUri=http://host.docker.internal:8080"]
