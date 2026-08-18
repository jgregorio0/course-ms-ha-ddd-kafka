# ==============================================================================
# Stage 1: Maven dependency fetcher
# ==============================================================================
FROM maven:3.9-eclipse-temurin-17 AS dependency-fetcher

WORKDIR /tmp/build

# Create a minimal pom.xml to resolve Confluent Avro Converter and all transitive dependencies
RUN echo '<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">' > pom.xml && \
    echo '  <modelVersion>4.0.0</modelVersion>' >> pom.xml && \
    echo '  <groupId>com.example</groupId>' >> pom.xml && \
    echo '  <artifactId>avro-converter-installer</artifactId>' >> pom.xml && \
    echo '  <version>1.0.0</version>' >> pom.xml && \
    echo '  <repositories>' >> pom.xml && \
    echo '    <repository>' >> pom.xml && \
    echo '      <id>confluent</id>' >> pom.xml && \
    echo '      <url>https://packages.confluent.io/maven/</url>' >> pom.xml && \
    echo '    </repository>' >> pom.xml && \
    echo '  </repositories>' >> pom.xml && \
    echo '  <dependencies>' >> pom.xml && \
    echo '    <dependency>' >> pom.xml && \
    echo '      <groupId>io.confluent</groupId>' >> pom.xml && \
    echo '      <artifactId>kafka-connect-avro-converter</artifactId>' >> pom.xml && \
    echo '      <version>7.6.0</version>' >> pom.xml && \
    echo '    </dependency>' >> pom.xml && \
    echo '  </dependencies>' >> pom.xml && \
    echo '</project>' >> pom.xml

# Download all required JARs into /tmp/build/target/dependencies
RUN mvn dependency:copy-dependencies -DoutputDirectory=target/dependencies

# ==============================================================================
# Stage 2: Final Debezium image
# ==============================================================================
FROM quay.io/debezium/connect:3.0

# Copy all resolved Maven JARs into Debezium's plugin directory
COPY --from=dependency-fetcher /tmp/build/target/dependencies /kafka/connect/kafka-connect-avro-converter