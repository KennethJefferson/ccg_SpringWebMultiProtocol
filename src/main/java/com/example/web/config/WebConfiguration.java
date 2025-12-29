package com.example.web.config;

import com.example.web.client.DeclarativeUsersClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.beans.factory.annotation.Qualifier;

/**
 * Web configuration for REST clients and HTTP service factories.
 *
 * Demonstrates:
 * - REST client bean configuration with base URL
 * - HTTP service proxy factory for declarative clients
 * - Custom qualifier annotations for disambiguation
 */
@Configuration
public class WebConfiguration {

    /**
     * Custom qualifier annotation for the external API REST client.
     * Using meta-annotations allows type-safe bean disambiguation.
     */
    @Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Qualifier
    public @interface ExternalApi {}

    /**
     * REST client configured with the external API base URL.
     * This bean is qualified with @ExternalApi for disambiguation.
     *
     * @param baseUrl Base URL from application properties
     * @param builder Spring-provided REST client builder
     * @return Configured RestClient instance
     */
    @Bean
    @ExternalApi
    RestClient externalApiRestClient(
            @Value("${external.api.base-url}") String baseUrl,
            RestClient.Builder builder) {
        return builder
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * HTTP Service Proxy Factory for creating declarative interface clients.
     * This factory can be reused for multiple declarative interfaces.
     *
     * @param restClient The qualified REST client
     * @return HttpServiceProxyFactory configured with the REST client adapter
     */
    @Bean
    HttpServiceProxyFactory httpServiceProxyFactory(@ExternalApi RestClient restClient) {
        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();
    }

    /**
     * Creates the declarative users client using the proxy factory.
     * The factory generates a proxy implementation of the interface
     * that handles HTTP calls automatically.
     *
     * @param factory The HTTP service proxy factory
     * @return Implementation of DeclarativeUsersClient
     */
    @Bean
    DeclarativeUsersClient declarativeUsersClient(HttpServiceProxyFactory factory) {
        return factory.createClient(DeclarativeUsersClient.class);
    }
}
