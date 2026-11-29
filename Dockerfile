FROM maven:3.9-eclipse-temurin-25@sha256:93b8a14ea2f412782e4e842651273b4d903e35cc496284f178fbbe2d67d00976 AS server-build
WORKDIR /app
COPY server/pom.xml .
RUN mvn dependency:go-offline -B
COPY server/src ./src
RUN mvn clean package -DskipTests -X

FROM eclipse-temurin:17-jre@sha256:541b08fc7f494edf14e436ff6bfb55767e4a115c87bfc547b8c5de957b58737f AS spring
WORKDIR /app
RUN apt update && apt install -y curl && rm -rf /var/lib/apt/lists/
COPY --from=server-build /app/target/*.jar app.jar
RUN useradd -m appuser
USER appuser
EXPOSE 3000
CMD ["java", "-jar", "app.jar"]