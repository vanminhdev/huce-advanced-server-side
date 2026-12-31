FROM eclipse-temurin:25-jdk AS dung
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q package -DskipTests \
 && java -Djarmode=tools -jar target/*.jar extract --layers --destination /app

FROM eclipse-temurin:25-jre
RUN useradd --system --uid 10001 ungdung
WORKDIR /app
COPY --from=dung /app/dependencies/ ./
COPY --from=dung /app/spring-boot-loader/ ./
COPY --from=dung /app/snapshot-dependencies/ ./
COPY --from=dung /app/application/ ./
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
