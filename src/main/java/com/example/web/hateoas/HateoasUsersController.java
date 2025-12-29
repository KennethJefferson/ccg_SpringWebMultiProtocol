package com.example.web.hateoas;

import com.example.web.client.DeclarativeUsersClient;
import com.example.web.model.User;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

/**
 * HATEOAS-enabled REST Controller implementing true RESTful principles.
 *
 * What makes this RESTful (not just HTTP/JSON):
 * - Hypermedia controls (links) guide client navigation
 * - Server drives client state through available links
 * - Client doesn't need hardcoded URLs except the entry point
 *
 * HAL Format (Hypertext Application Language):
 * - _links: Contains hypermedia links
 * - _embedded: Contains embedded resources in collections
 *
 * Benefits of HATEOAS:
 * - Self-documenting API
 * - Evolvable API (URLs can change)
 * - State-driven UI (buttons enabled based on available links)
 * - Reduced client-server coupling
 */
@RestController
@RequestMapping(value = "/api/hateoas/users", produces = MediaTypes.HAL_JSON_VALUE)
public class HateoasUsersController {

    private final DeclarativeUsersClient usersClient;
    private final UserModelAssembler assembler;

    public HateoasUsersController(DeclarativeUsersClient usersClient, UserModelAssembler assembler) {
        this.usersClient = usersClient;
        this.assembler = assembler;
    }

    /**
     * GET /api/hateoas/users - Fetch all users as HATEOAS collection.
     *
     * Returns HAL format with:
     * - _embedded.users: Array of user resources
     * - _links.self: Link to this collection
     *
     * @return CollectionModel containing users with hypermedia links
     */
    @GetMapping
    public CollectionModel<EntityModel<User>> getAllUsers() {
        Collection<EntityModel<User>> users = usersClient.users().stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(users,
                linkTo(methodOn(HateoasUsersController.class).getAllUsers()).withSelfRel()
        );
    }

    /**
     * GET /api/hateoas/users/{id} - Fetch a single user with hypermedia.
     *
     * @param id User ID
     * @return EntityModel containing user with self and collection links
     */
    @GetMapping("/{id}")
    public EntityModel<User> getUser(@PathVariable int id) {
        User user = usersClient.user(id);
        return assembler.toModel(user);
    }

    /**
     * GET /api/hateoas/users/{id}/posts - Fetch user's posts.
     * Demonstrates related resource links in HATEOAS.
     *
     * @param id User ID
     * @return Collection of posts (simplified for demo)
     */
    @GetMapping("/{id}/posts")
    public CollectionModel<Object> getUserPosts(@PathVariable int id) {
        Collection<Object> posts = usersClient.userPosts(id);

        return CollectionModel.of(posts,
                linkTo(methodOn(HateoasUsersController.class).getUserPosts(id)).withSelfRel(),
                linkTo(methodOn(HateoasUsersController.class).getUser(id)).withRel("user")
        );
    }

    /**
     * DELETE /api/hateoas/users/{id} - Delete a user.
     * Link to this only appears if delete is allowed.
     *
     * @param id User ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable int id) {
        System.out.println("HATEOAS: Deleting user " + id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/hateoas - API root with navigation links.
     * Entry point for HATEOAS API discovery.
     *
     * @return Links to available API resources
     */
    @GetMapping(value = "", produces = MediaTypes.HAL_JSON_VALUE)
    public EntityModel<Void> apiRoot() {
        return EntityModel.of(null,
                linkTo(methodOn(HateoasUsersController.class).getAllUsers()).withRel("users"),
                linkTo(methodOn(HateoasUsersController.class).apiRoot()).withSelfRel()
        );
    }
}
