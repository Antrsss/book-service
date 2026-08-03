# Official AWS Lambda Base Image for Java 21
FROM public.ecr.aws/lambda/java:21

# Set working directory to Lambda task root
WORKDIR ${LAMBDA_TASK_ROOT}

# Copy the built fat JAR directly into task root
COPY target/book-service-0.0.1-SNAPSHOT.jar app.jar

# Extract the Spring Boot fat JAR, move classes and dependencies to Lambda root, and clean up
RUN jar xf app.jar && \
    cp -r BOOT-INF/classes/* . && \
    mkdir -p lib && \
    cp -r BOOT-INF/lib/* lib/ && \
    rm -rf app.jar BOOT-INF META-INF/maven

# Specify the Handler class method
CMD [ "com.zgirskaya.bookservice.handler.BookProcessorHandler::handleRequest" ]