FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S app && adduser -S app -G app

COPY --chown=app:app target/*.jar app.jar

USER app

EXPOSE 8503

ENTRYPOINT ["java", "-jar", "app.jar"]