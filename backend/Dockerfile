FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

RUN ./mvnw -B dependency:go-offline

COPY src/ src/

RUN ./mvnw -B clean package -DskipTests


FROM eclipse-temurin:21-jre AS runtime

WORKDIR /app

RUN groupadd --system devtask && \
    useradd --system --gid devtask devtask

COPY --from=build /app/target/*.jar app.jar

USER devtask

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]