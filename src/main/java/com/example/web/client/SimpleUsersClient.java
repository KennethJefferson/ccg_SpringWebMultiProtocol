package com.example.web.client;

import com.example.web.config.WebConfiguration.ExternalApi;
import com.example.web.model.User;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collection;

/**
 * Simple (manual) REST client demonstrating low-level HTTP client usage.
 *
 * This approach shows:
 * - Direct use of RestClient for HTTP operations
 * - ParameterizedTypeReference for generic type handling
 * - Java's type erasure workaround for collections
 *
 * Key Concept: ParameterizedTypeReference
 * Java generics are erased at runtime, meaning List<User>.class doesn't exist.
 * We use ParameterizedTypeReference with an anonymous subclass to capture
 * the generic type information through the supertype hierarchy.
 */
@Component
public class SimpleUsersClient {

    private final RestClient restClient;

    /**
     * Type reference for deserializing Collection<User>.
     * The anonymous class {} captures the generic type at compile time.
     */
    private static final ParameterizedTypeReference<Collection<User>> USERS_TYPE_REF =
            new ParameterizedTypeReference<>() {};

    /**
     * Constructor injection with qualified REST client.
     *
     * @param restClient The external API REST client (qualified via @ExternalApi)
     */
    public SimpleUsersClient(@ExternalApi RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Fetches all users from the external API.
     * Uses ParameterizedTypeReference to handle the generic Collection<User> return type.
     *
     * @return Collection of User objects
     */
    public Collection<User> users() {
        return restClient
                .get()
                .uri("/users")
                .retrieve()
                .body(USERS_TYPE_REF);
    }

    /**
     * Fetches a single user by ID.
     * For non-generic types, we can use the simple .class syntax.
     *
     * @param id User ID
     * @return User object
     */
    public User user(int id) {
        return restClient
                .get()
                .uri("/users/{id}", id)
                .retrieve()
                .body(User.class);
    }
}
