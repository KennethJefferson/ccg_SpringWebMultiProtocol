package com.example.web;

import com.example.web.client.DeclarativeUsersClient;
import com.example.web.client.SimpleUsersClient;
import com.example.web.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Spring Web Multi-Protocol application.
 *
 * Tests:
 * - Application context loading
 * - REST client functionality
 * - HTTP endpoints
 * - MVC views
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SpringWebMultiProtocolApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private SimpleUsersClient simpleUsersClient;

    @Autowired
    private DeclarativeUsersClient declarativeUsersClient;

    @Test
    void contextLoads() {
        // Verifies the application context loads successfully
        assertThat(simpleUsersClient).isNotNull();
        assertThat(declarativeUsersClient).isNotNull();
    }

    @Test
    void simpleClientFetchesUsers() {
        Collection<User> users = simpleUsersClient.users();

        assertThat(users).isNotNull();
        assertThat(users).isNotEmpty();
        assertThat(users.size()).isGreaterThan(0);
    }

    @Test
    void declarativeClientFetchesUsers() {
        Collection<User> users = declarativeUsersClient.users();

        assertThat(users).isNotNull();
        assertThat(users).isNotEmpty();
    }

    @Test
    void declarativeClientFetchesSingleUser() {
        User user = declarativeUsersClient.user(1);

        assertThat(user).isNotNull();
        assertThat(user.id()).isEqualTo(1);
        assertThat(user.name()).isNotBlank();
    }

    @Test
    void restApiReturnsUsers() {
        ResponseEntity<User[]> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/users",
                User[].class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThan(0);
    }

    @Test
    void restApiReturnsSingleUser() {
        ResponseEntity<User> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/users/1",
                User.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(1);
    }

    @Test
    void hateoasApiReturnsLinkedUsers() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/hateoas/users",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        // Verify HAL format with _links
        assertThat(response.getBody()).contains("_links");
        assertThat(response.getBody()).contains("_embedded");
    }

    @Test
    void mvcViewRendersHtml() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/users",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).contains("<html");
        assertThat(response.getBody()).contains("User Directory");
    }

    @Test
    void graphiqlEndpointAvailable() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/graphiql",
                String.class
        );

        // GraphiQL redirects or returns HTML
        assertThat(response.getStatusCode().is2xxSuccessful() ||
                   response.getStatusCode().is3xxRedirection()).isTrue();
    }
}
