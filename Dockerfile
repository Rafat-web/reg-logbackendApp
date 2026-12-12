
FROM eclipse-temurin:26-jdk AS build
WORKDIR /workspace

COPY . .
RUN chmod +x mvnw
RUN ./mvnw -DskipTests package

FROM eclipse-temurin:26-jre
WORKDIR /app

COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar", "--spring.jpa.hibernate.ddl-auto=update"]
