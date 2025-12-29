package com.example.web.controller;

import com.example.web.client.DeclarativeUsersClient;
import com.example.web.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * Standard Spring MVC REST Controller for User resources.
 *
 * Demonstrates:
 * - @RestController (combines @Controller + @ResponseBody)
 * - HTTP method mappings (@GetMapping, @PostMapping, etc.)
 * - Path variables and request parameters
 * - JSON response handling
 *
 * Note: This is HTTP/JSON, not truly RESTful (no hypermedia).
 * See HateoasUsersController for actual REST with HATEOAS.
 */
@RestController
@RequestMapping("/api/users")
public class UsersController {

    private final DeclarativeUsersClient usersClient;

    public UsersController(DeclarativeUsersClient usersClient) {
        this.usersClient = usersClient;
    }

    /**
     * GET /api/users - Fetch all users.
     *
     * @return Collection of all users as JSON
     */
    @GetMapping
    public Collection<User> getAllUsers() {
        return usersClient.users();
    }

    /**
     * GET /api/users/{id} - Fetch a single user by ID.
     *
     * @param id User ID (path variable)
     * @return Single user as JSON
     */
    @GetMapping("/{id}")
    public User getUser(@PathVariable int id) {
        return usersClient.user(id);
    }

    /**
     * GET /api/users/search?name=... - Search users by name.
     * Demonstrates @RequestParam usage.
     *
     * @param name Name to search for (query parameter)
     * @return Filtered users matching the name
     */
    @GetMapping("/search")
    public Collection<User> searchUsers(@RequestParam String name) {
        return usersClient.users().stream()
                .filter(user -> user.name().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }

    /**
     * POST /api/users - Create a new user (demo endpoint).
     * In a real app, this would persist the user.
     *
     * @param user User object from request body
     * @return Created user with 201 status
     */
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        // Demo: In real app, would save to database
        System.out.println("Creating user: " + user.name());
        return ResponseEntity.status(201).body(user);
    }

    /**
     * DELETE /api/users/{id} - Delete a user (demo endpoint).
     *
     * @param id User ID to delete
     * @return 204 No Content on success
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable int id) {
        // Demo: In real app, would delete from database
        System.out.println("Deleting user: " + id);
        return ResponseEntity.noContent().build();
    }
}
