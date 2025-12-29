package com.example.web.model;

/**
 * Address domain object representing a user's physical address.
 *
 * @param street  Street address
 * @param suite   Apartment/Suite number
 * @param city    City name
 * @param zipcode Postal/ZIP code
 * @param geo     Geographic coordinates (latitude/longitude)
 */
public record Address(
    String street,
    String suite,
    String city,
    String zipcode,
    Geo geo
) {}
