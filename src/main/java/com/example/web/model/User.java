package com.example.web.model;

/**
 * User domain object representing a user from the external API.
 * Uses Java record for immutable, concise data carrier.
 *
 * @param id       Unique user identifier
 * @param name     Full name of the user
 * @param username Login username
 * @param email    Email address
 * @param address  Nested address information
 * @param phone    Phone number
 * @param website  Personal website URL
 * @param company  Company information
 */
public record User(
    int id,
    String name,
    String username,
    String email,
    Address address,
    String phone,
    String website,
    Company company
) {
    /**
     * Creates a simplified User without nested objects.
     * Useful for GraphQL and gRPC responses where you may not need all data.
     */
    public static User simple(int id, String name, String username, String email) {
        return new User(id, name, username, email, null, null, null, null);
    }
}
