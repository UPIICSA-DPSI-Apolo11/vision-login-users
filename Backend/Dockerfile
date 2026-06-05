# Etapa de compilación
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build

# Copia pom para cachear dependencias
COPY pom.xml .
RUN mvn -B -DskipTests dependency:go-offline

# Copia código fuente y compila
COPY src ./src
RUN mvn -B -DskipTests package

# Etapa de ejecución
FROM eclipse-temurin:17-jre-jammy
ARG JAR_FILE=/build/target/*.jar

# Crea usuario no-root
RUN addgroup --system app && adduser --system --ingroup app app

# Copia el jar desde la etapa de build
COPY --from=builder ${JAR_FILE} /app/app.jar
WORKDIR /app

EXPOSE 8090

ENV JAVA_OPTS=""
# No incluir secretos aquí; pásalos en tiempo de ejecución
# Ejemplo: -e DB_HOST=... -e MYSQL_PASSWORD=...

USER app

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
