FROM eclipse-temurin:17-jdk-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

RUN apk add --no-cache wget && wget https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem -O /opt/rds-ca-bundle.pem && apk del wget

COPY --chown=appuser:appgroup ../applications/app-service/build/libs/*.jar procedure.jar

ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=70 \
               -Djava.security.egd=file:/dev/./urandom \
               -XX:+ExitOnOutOfMemoryError"

VOLUME /tmp

USER appuser

EXPOSE 8070

ENTRYPOINT [ "sh", "-c", "java $JAVA_OPTS  -jar procedure.jar" ]
