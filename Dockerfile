FROM maven:3.9-eclipse-temurin-17

RUN apt-get update && apt-get install -y wget \
 && wget -q -O /tmp/chrome.deb https://dl.google.com/linux/direct/google-chrome-stable_current_amd64.deb \
 && apt-get install -y /tmp/chrome.deb \
 && rm /tmp/chrome.deb

WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src

CMD ["mvn", "-B", "test", "-Dheadless=true", "-Dbrowser.args=--no-sandbox,--disable-dev-shm-usage"]