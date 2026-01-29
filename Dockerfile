FROM gradle:7.6.1-jdk17-jammy as build

ENV APP_HOME=/apps

WORKDIR $APP_HOME

COPY ./realty-recommend-api/build.gradle.kts $APP_HOME
COPY ./realty-recommend-api/settings.gradle.kts $APP_HOME
COPY ./realty-recommend-api/gradlew $APP_HOME

COPY ./realty-recommend-api/gradle $APP_HOME/gradle

RUN chmod +x gradlew

RUN ./gradlew build || return 0

COPY ./realty-recommend-api/src $APP_HOME/src

RUN ./gradlew clean build

FROM openjdk:17.0.2-jdk

ENV APP_HOME=/apps
ARG ARTIFACT_NAME=app.jar
ARG JAR_FILE_PATH=build/libs/realty-recommend-0.0.1-SNAPSHOT.jar

WORKDIR $APP_HOME

#COPY --from=build /apps/build/libs/demo-0.0.1-SNAPSHOT.jar app.jar
COPY --from=build $APP_HOME/$JAR_FILE_PATH $ARTIFACT_NAME

#ENTRYPOINT ["java", "-XX:+UnlockExperimentalVMOptions", "-XX:+UseCGroupMemoryLimitForHeap", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
ENTRYPOINT ["java", "-jar", "app.jar", "-Djava.net.preferIPv4Stack=true", "--spring.profiles.active=prod"]