package com.example.web.graphql;

import com.example.web.client.DeclarativeUsersClient;
import com.example.web.model.Address;
import com.example.web.model.User;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GraphQL Controller implementing query and mutation resolvers.
 *
 * GraphQL Concepts:
 * - Schema-first: Define schema in .graphqls files
 * - Resolvers: Java methods that provide data for schema types
 * - Selective fetching: Clients request only needed fields
 * - Graph traversal: Nested types resolved on demand
 *
 * Annotations:
 * - @QueryMapping: Resolves Query type fields
 * - @MutationMapping: Resolves Mutation type fields
 * - @SchemaMapping: Resolves nested type fields
 * - @BatchMapping: Batch-resolves nested fields (N+1 prevention)
 */
@Controller
public class GraphQLController {

    private final DeclarativeUsersClient usersClient;

    public GraphQLController(DeclarativeUsersClient usersClient) {
        this.usersClient = usersClient;
    }

    // ==================== QUERY RESOLVERS ====================

    /**
     * Resolves Query.users - fetches all users.
     *
     * GraphQL query:
     * query {
     *   users {
     *     id
     *     name
     *     email
     *   }
     * }
     *
     * @return Collection of all users
     */
    @QueryMapping
    public Collection<User> users() {
        return usersClient.users();
    }

    /**
     * Resolves Query.user(id) - fetches a single user.
     *
     * GraphQL query:
     * query {
     *   user(id: 1) {
     *     name
     *     email
     *     address {
     *       city
     *     }
     *   }
     * }
     *
     * @param id User ID from query argument
     * @return Single user or null if not found
     */
    @QueryMapping
    public User user(@Argument int id) {
        return usersClient.user(id);
    }

    /**
     * Resolves Query.searchUsers(name) - searches by name.
     *
     * @param name Search term
     * @return Filtered users
     */
    @QueryMapping
    public Collection<User> searchUsers(@Argument String name) {
        return usersClient.users().stream()
                .filter(u -> u.name().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }

    // ==================== SCHEMA MAPPING (Individual Resolution) ====================

    /**
     * Resolves User.address field individually.
     *
     * This demonstrates the N+1 problem:
     * - For each user, this method is called once
     * - If fetching 10 users, this runs 10 times
     *
     * Use @BatchMapping instead to batch these calls.
     *
     * @param user Parent user object
     * @return Address for the user
     */
    // @SchemaMapping(typeName = "User", field = "address")
    // public Address getAddress(User user) {
    //     System.out.println("Resolving address for user: " + user.name());
    //     return user.address();
    // }

    // ==================== BATCH MAPPING (N+1 Prevention) ====================

    /**
     * Batch-resolves User.address for multiple users at once.
     *
     * IMPORTANT: Prevents N+1 query problem!
     * Instead of calling address resolver N times (once per user),
     * this is called ONCE with all users.
     *
     * Real-world usage:
     * - Make one database query: SELECT * FROM addresses WHERE user_id IN (...)
     * - Or one service call: addressService.findByUserIds(userIds)
     *
     * @param users List of parent User objects
     * @return Map of User -> Address
     */
    @BatchMapping
    public Map<User, Address> address(List<User> users) {
        System.out.println("Batch resolving addresses for " + users.size() + " users");

        // In real app: Single query/call for all addresses
        // var addresses = addressService.findByUserIds(users.stream().map(User::id).toList());

        Map<User, Address> addressMap = new HashMap<>();
        for (User user : users) {
            // Here we already have the address on the user object
            // In a real scenario, this would be from a batch fetch
            addressMap.put(user, user.address());
        }
        return addressMap;
    }

    // ==================== MUTATION RESOLVERS ====================

    /**
     * Resolves Mutation.createUser - creates a new user.
     *
     * GraphQL mutation:
     * mutation {
     *   createUser(input: {name: "John", username: "john", email: "john@test.com"}) {
     *     id
     *     name
     *   }
     * }
     *
     * @param input User creation input
     * @return Created user (with generated ID)
     */
    @MutationMapping
    public User createUser(@Argument CreateUserInput input) {
        System.out.println("GraphQL: Creating user " + input.name());

        // Demo: Generate fake ID, in real app would come from database
        return User.simple(
                (int) (Math.random() * 1000) + 100,
                input.name(),
                input.username(),
                input.email()
        );
    }

    /**
     * Resolves Mutation.deleteUser - deletes a user.
     *
     * @param id User ID to delete
     * @return true if deleted successfully
     */
    @MutationMapping
    public boolean deleteUser(@Argument int id) {
        System.out.println("GraphQL: Deleting user " + id);
        // Demo: Always return true
        return true;
    }

    /**
     * Input record for createUser mutation.
     * Matches the GraphQL input type CreateUserInput.
     */
    public record CreateUserInput(
            String name,
            String username,
            String email,
            String phone,
            String website
    ) {}
}
