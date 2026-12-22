FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 appuser
COPY target/tp30-ci-demo-1.0.0.jar app.jar
USER 10001
EXPOSE 8282
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
