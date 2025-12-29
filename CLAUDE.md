# CLAUDE.md - AI Assistant Instructions

## Project Overview

**Project:** Spring Web Multi-Protocol Demo
**Type:** Spring Boot 3.4 Web Application
**Language:** Java 24
**Purpose:** Demonstrates multiple web programming paradigms in a single application

## Quick Reference

### Build & Run
```bash
mvn clean package           # Build (compiles protobuf)
mvn spring-boot:run         # Run application
mvn test                    # Run tests
```

### Key Ports
- HTTP: 8080
- gRPC: 9090

### Main Endpoints
- REST: `/api/users`
- HATEOAS: `/api/hateoas/users`
- HTML: `/users`
- GraphQL: `/graphql`
- GraphiQL: `/graphiql`

## Project Structure

```
src/main/java/com/example/web/
├── SpringWebMultiProtocolApplication.java  # Entry point
├── client/                                  # HTTP clients
│   ├── SimpleUsersClient.java              # Manual RestClient
│   └── DeclarativeUsersClient.java         # Interface-based
├── config/
│   └── WebConfiguration.java               # Bean configuration
├── controller/
│   ├── UsersController.java                # REST/JSON
│   └── MvcController.java                  # HTML views
├── hateoas/
│   ├── HateoasUsersController.java         # Hypermedia API
│   └── UserModelAssembler.java             # Link builder
├── graphql/
│   └── GraphQLController.java              # GraphQL resolvers
├── grpc/
│   └── UsersGrpcService.java               # gRPC implementation
└── model/
    ├── User.java, Address.java, Geo.java, Company.java
```

## Key Concepts to Understand

### 1. ParameterizedTypeReference
Java generics are erased at runtime. To deserialize `Collection<User>`:
```java
new ParameterizedTypeReference<Collection<User>>() {}
```
The anonymous class `{}` captures generic info through inheritance.

### 2. Declarative HTTP Clients
```java
public interface DeclarativeUsersClient {
    @GetExchange("/users")
    Collection<User> users();
}
```
`HttpServiceProxyFactory` creates implementation at runtime.

### 3. Bean Qualifiers
Custom qualifier for disambiguation:
```java
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Qualifier
public @interface ExternalApi {}
```

### 4. HATEOAS
- `EntityModel<T>`: Single resource with links
- `CollectionModel<T>`: Collection with links
- `RepresentationModelAssembler`: Reusable link creation

### 5. GraphQL BatchMapping
Prevents N+1 queries:
```java
@BatchMapping
public Map<User, Address> address(List<User> users) {
    // Called once, not N times
}
```

### 6. gRPC
- Proto file → Code generation via Maven plugin
- Extend generated `*ImplBase` class
- Use `StreamObserver` for responses
- Runs on HTTP/2 (port 9090)

## Common Tasks

### Add New REST Endpoint
1. Add method to `UsersController.java`
2. Use `@GetMapping`, `@PostMapping`, etc.

### Add New GraphQL Query
1. Add to `users.graphqls` schema
2. Add `@QueryMapping` method in `GraphQLController.java`

### Add New gRPC Method
1. Add to `users.proto`
2. Run `mvn compile` to regenerate
3. Override method in `UsersGrpcService.java`

### Add New Thymeleaf Page
1. Create `.html` in `src/main/resources/templates/`
2. Add controller method returning view name
3. Pass data via `Model.addAttribute()`

## Testing Commands

```bash
# REST
curl http://localhost:8080/api/users
curl http://localhost:8080/api/users/1

# HATEOAS
curl http://localhost:8080/api/hateoas/users

# GraphQL
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "{ users { id name } }"}'

# gRPC
grpcurl -plaintext localhost:9090 com.example.web.grpc.UserService/GetAllUsers
```

## External Dependencies

This app calls `https://jsonplaceholder.typicode.com` for sample data.
If network issues occur, mock the data locally.

## Modification Guidelines

1. **Keep protocols independent** - Each protocol demo should work standalone
2. **Preserve learning comments** - Inline docs explain concepts
3. **Test after changes** - Run `mvn test` before committing
4. **Update docs** - Keep README/USAGE in sync with changes

## Known Issues

- gRPC requires protobuf compilation (`mvn compile`)
- GraphQL introspection enabled (disable for production)
- No authentication (demo only)
