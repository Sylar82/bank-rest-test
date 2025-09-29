FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Копируем pom и Maven Wrapper
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

# Делаем скрипт исполняемым
RUN chmod +x mvnw

# Загружаем зависимости
RUN ./mvnw dependency:go-offline

# Копируем исходники
COPY src ./src

# Сборка
RUN ./mvnw package -DskipTests

ENTRYPOINT ["java","-Xms256m","-Xmx512m","-jar","target/bankrest-0.0.1-SNAPSHOT.jar"]

EXPOSE 8080
