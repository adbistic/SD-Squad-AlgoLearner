package com.algolearn.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The AlgoLearn backend: a Spring Boot server that keeps the student's progress
 * in an H2 database and shares it with the desktop app through a REST API.
 * <p>
 * Start it with {@code mvn spring-boot:run} (or the green ▶ next to main in
 * IntelliJ), then start the app. The server listens on http://localhost:8080.
 */
@SpringBootApplication
public class ProgressServer {

    public static void main(String[] args) {
        SpringApplication.run(ProgressServer.class, args);
    }
}
