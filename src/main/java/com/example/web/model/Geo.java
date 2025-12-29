package com.example.web.model;

/**
 * Geographic coordinates for an address.
 *
 * @param lat Latitude coordinate
 * @param lng Longitude coordinate
 */
public record Geo(
    String lat,
    String lng
) {}
