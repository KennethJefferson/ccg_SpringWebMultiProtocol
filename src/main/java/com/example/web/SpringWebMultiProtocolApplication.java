package com.example.web;

import com.example.web.client.DeclarativeUsersClient;
import com.example.web.client.SimpleUsersClient;
import com.example.web.model.User;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Collection;

/**
 * Main Spring Boot Application demonstrating multiple web programming paradigms:
 * - REST Client (declarative interfaces)
 * - Spring MVC controllers
 * - Thymeleaf server-side templates
 * - HATEOAS hypermedia
 * - GraphQL endpoints
 * - gRPC services
 */
@SpringBootApplication
public class SpringWebMultiProtocolApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringWebMultiProtocolApplication.class, args);
    }

    /**
     * Demonstrates the REST clients on application startup.
     * Shows both simple (manual) and declarative (interface-based) client approaches.
     */
    @Bean
    ApplicationRunner runner(SimpleUsersClient simpleClient, DeclarativeUsersClient declarativeClient) {
        return args -> {
            System.out.println("\n========================================");
            System.out.println("Spring Web Multi-Protocol Demo Started!");
            System.out.println("========================================\n");

            // Demonstrate simple REST client
            System.out.println("--- Simple REST Client Demo ---");
            Collection<User> users = simpleClient.users();
            System.out.println("Fetched " + users.size() + " users via simple client");
            users.stream().limit(3).forEach(u ->
                System.out.println("  - " + u.name() + " (" + u.email() + ")")
            );

            // Demonstrate declarative REST client
            System.out.println("\n--- Declarative REST Client Demo ---");
            Collection<User> declarativeUsers = declarativeClient.users();
            System.out.println("Fetched " + declarativeUsers.size() + " users via declarative client");

            // Fetch single user
            User singleUser = declarativeClient.user(1);
            System.out.println("Single user: " + singleUser.name());

            System.out.println("\n========================================");
            System.out.println("Available Endpoints:");
            System.out.println("  HTTP/REST:  http://localhost:8080/api/users");
            System.out.println("  HATEOAS:    http://localhost:8080/api/hateoas/users");
            System.out.println("  MVC/HTML:   http://localhost:8080/users");
            System.out.println("  GraphQL:    http://localhost:8080/graphql");
            System.out.println("  GraphiQL:   http://localhost:8080/graphiql");
            System.out.println("  gRPC:       localhost:9090 (UserService)");
            System.out.println("========================================\n");
        };
    }
}
