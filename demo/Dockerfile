FROM maven:3.9.9-eclipse-temurin-17

WORKDIR /workspace

COPY pom.xml .
COPY src ./src

RUN mvn --batch-mode -DskipTests package

CMD ["mvn", "--batch-mode", "test"]
