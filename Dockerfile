FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apt-get update && apt-get install -y -qq maven \
  && mvn -q -DskipTests package \
  && mv target/detailer-*.jar /app/app.jar

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y -qq libredwg-tools \
  && rm -rf /var/lib/apt/lists/* \
  && mkdir -p /data/uploads /data/extracted
COPY --from=build /app/app.jar /app/app.jar
COPY docker/entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh
ENV SPRING_PROFILES_ACTIVE=railway \
    STORAGE_DIR=/data/uploads \
    EXTRACT_DIR=/data/extracted \
    DWG_CONVERTER=dwg2dxf
EXPOSE 8080
ENTRYPOINT ["/app/entrypoint.sh"]
