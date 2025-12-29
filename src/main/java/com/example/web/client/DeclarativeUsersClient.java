package com.example.web.client;

import com.example.web.model.User;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.Collection;

/**
 * Declarative interface-based REST client using Spring's HTTP Interface support.
 *
 * This approach demonstrates:
 * - Clean, declarative API definitions using interfaces
 * - @GetExchange for HTTP GET operations (analogous to @GetMapping on server side)
 * - Automatic proxy generation via HttpServiceProxyFactory
 * - Zero boilerplate HTTP handling code
 *
 * Benefits over manual REST client:
 * - More readable and maintainable
 * - Type-safe method signatures
 * - Automatic JSON serialization/deserialization
 * - Easy to mock for testing
 *
 * Note: Spring Framework 7 / Spring Boot 4 will support automatic registration
 * with a simple annotation, eliminating the factory bean configuration.
 */
public interface DeclarativeUsersClient {

    /**
     * Fetches all users from the /users endpoint.
     * The @GetExchange annotation indicates an HTTP GET request.
     *
     * @return Collection of User objects
     */
    @GetExchange("/users")
    Collection<User> users();

    /**
     * Fetches a single user by ID.
     * Path variables are automatically interpolated.
     *
     * @param id User ID (path variable)
     * @return Single User object
     */
    @GetExchange("/users/{id}")
    User user(@PathVariable int id);

    /**
     * Fetches posts for a specific user.
     * Demonstrates query parameter usage in declarative clients.
     *
     * @param userId User ID for filtering posts
     * @return Collection of posts (as generic Object for demo)
     */
    @GetExchange("/posts?userId={userId}")
    Collection<Object> userPosts(@PathVariable int userId);
}
