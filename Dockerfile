# ---------- Etapa 1: compilar con Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

# ---------- Etapa 2: ejecutar el .jar ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Memoria ajustada al plan gratuito de Render (512 MB)
ENV JAVA_OPTS="-Xmx380m -XX:+UseSerialGC -XX:MaxMetaspaceSize=128m"
EXPOSE 8080
# Render indica el puerto en la variable PORT
CMD ["sh", "-c", "java $JAVA_OPTS -Dserver.port=${PORT:-8080} -jar app.jar"]
