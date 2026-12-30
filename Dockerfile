FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml maven-settings.xml ./
COPY src src
# 테스트는 GitHub Actions에서 따로 돌립니다.
RUN mvn -B -q -s maven-settings.xml package -DskipTests

FROM tomcat:11.0-jre21-temurin
# 메모리 512MB, CPU 0.1개인 무료 서버에서 빨리 켜지도록 맞춥니다.
ENV CATALINA_OPTS="-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:MaxRAMPercentage=50"
COPY --from=build /app/target/blog-writer.war webapps/ROOT.war
# 화면을 한 번씩 열어 JSP를 미리 변환해 둡니다. 열리지 않는 화면이 있으면 여기서 멈춥니다.
RUN set -e; url=http://localhost:8080; visit() { curl -fsSL -b /tmp/jar -c /tmp/jar -o /dev/null "$@"; }; \
    catalina.sh start; \
    visit --retry 60 --retry-delay 1 --retry-all-errors "$url/"; \
    visit -d action=sample "$url/"; \
    for page in memo prompt check ending design; do visit "$url/$page"; done; \
    catalina.sh stop; rm /tmp/jar
# 서버가 정해 준 PORT로 엽니다.
CMD sed -i "s/port=\"8080\"/port=\"${PORT:-8080}\"/" conf/server.xml && exec catalina.sh run
