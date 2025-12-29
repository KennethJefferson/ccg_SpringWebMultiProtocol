package com.example.web.model;

/**
 * Company information associated with a user.
 *
 * @param name        Company name
 * @param catchPhrase Company slogan/catchphrase
 * @param bs          Business description/buzzwords
 */
public record Company(
    String name,
    String catchPhrase,
    String bs
) {}
