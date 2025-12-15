# 基础环境
FROM openjdk:8


ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"



RUN mkdir -p /workspace

WORKDIR /workspace

EXPOSE 5220

ADD ./target/crmeb-front.jar ./

CMD java $JAVA_OPTS -jar crmeb-front.jar


