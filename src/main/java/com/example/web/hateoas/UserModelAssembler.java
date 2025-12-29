package com.example.web.hateoas;

import com.example.web.model.User;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

/**
 * HATEOAS Model Assembler for User entities.
 *
 * RepresentationModelAssembler converts domain objects to HATEOAS-enabled representations
 * with hypermedia links. This is the core of RESTful API design.
 *
 * Key HATEOAS Concepts:
 * - EntityModel: Wraps a domain object with links
 * - CollectionModel: Wraps a collection with links
 * - Links: Navigable URLs with rel (relationship) descriptors
 *
 * Link Relations (rel):
 * - "self": Current resource URL
 * - "collection": Parent collection URL
 * - Custom rels: Application-specific relationships
 */
@Component
public class UserModelAssembler implements RepresentationModelAssembler<User, EntityModel<User>> {

    /**
     * Converts a User domain object to an EntityModel with hypermedia links.
     *
     * Links added:
     * - self: Link to this specific user
     * - all: Link to the users collection
     * - posts: Link to user's posts (demonstrates related resources)
     *
     * @param user The domain object to wrap
     * @return EntityModel containing the user and hypermedia links
     */
    @Override
    public EntityModel<User> toModel(User user) {
        return EntityModel.of(user,
                // Self link - current resource
                linkTo(methodOn(HateoasUsersController.class).getUser(user.id())).withSelfRel(),
                // Collection link - parent collection
                linkTo(methodOn(HateoasUsersController.class).getAllUsers()).withRel("all"),
                // Related resource link - user's posts
                linkTo(methodOn(HateoasUsersController.class).getUserPosts(user.id())).withRel("posts")
        );
    }

    /**
     * Creates an EntityModel with conditional links based on entity state.
     * Demonstrates dynamic link generation based on business logic.
     *
     * @param user The user entity
     * @param includeDeleteLink Whether to include delete link
     * @return EntityModel with conditional links
     */
    public EntityModel<User> toModelWithConditionalLinks(User user, boolean includeDeleteLink) {
        EntityModel<User> model = EntityModel.of(user,
                linkTo(methodOn(HateoasUsersController.class).getUser(user.id())).withSelfRel(),
                linkTo(methodOn(HateoasUsersController.class).getAllUsers()).withRel("all")
        );

        // Conditional link - only show delete if allowed
        // In real app: if (user.isDeletable() || currentUser.isAdmin())
        if (includeDeleteLink) {
            model.add(linkTo(methodOn(HateoasUsersController.class).deleteUser(user.id())).withRel("delete"));
        }

        return model;
    }
}
