FROM eclipse-temurin:25-jre-alpine-3.24

WORKDIR /app

RUN addgroup -S app && adduser -S app -G app

COPY --chown=app:app target/*.jar app.jar

USER app

EXPOSE 8504

ENTRYPOINT ["java", "-jar", "app.jar"]