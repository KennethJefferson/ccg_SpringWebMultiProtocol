# Usage Guide - Spring Web Multi-Protocol Demo

## Table of Contents

1. [Getting Started](#getting-started)
2. [REST Client Usage](#rest-client-usage)
3. [HTTP API Endpoints](#http-api-endpoints)
4. [HATEOAS Navigation](#hateoas-navigation)
5. [GraphQL Operations](#graphql-operations)
6. [gRPC Services](#grpc-services)
7. [Server-Side Rendering](#server-side-rendering)
8. [Common Patterns](#common-patterns)

---

## Getting Started

### Prerequisites

```bash
# Check Java version (24 or 21+ required)
java -version

# Check Maven
mvn -version
```

### Running the Application

```bash
# Standard run
mvn spring-boot:run

# With debug logging
mvn spring-boot:run -Dspring-boot.run.arguments="--logging.level.com.example.web=DEBUG"

# Package and run
mvn clean package -DskipTests
java -jar target/spring-web-multi-protocol-1.0.0.jar
```

### Verify Startup

On successful startup, you'll see:
```
========================================
Spring Web Multi-Protocol Demo Started!
========================================

--- Simple REST Client Demo ---
Fetched 10 users via simple client
  - Leanne Graham (Sincere@april.biz)
  - Ervin Howell (Shanna@melissa.tv)
  - Clementine Bauch (Nathan@yesenia.net)

--- Declarative REST Client Demo ---
Fetched 10 users via declarative client
Single user: Leanne Graham

========================================
Available Endpoints:
  HTTP/REST:  http://localhost:8080/api/users
  HATEOAS:    http://localhost:8080/api/hateoas/users
  MVC/HTML:   http://localhost:8080/users
  GraphQL:    http://localhost:8080/graphql
  GraphiQL:   http://localhost:8080/graphiql
  gRPC:       localhost:9090 (UserService)
========================================
```

---

## REST Client Usage

### Simple Client (Manual Approach)

```java
@Autowired
private SimpleUsersClient simpleClient;

// Fetch all users
Collection<User> users = simpleClient.users();

// Fetch single user
User user = simpleClient.user(1);
```

**Key Point:** Uses `ParameterizedTypeReference` for generic types:
```java
private static final ParameterizedTypeReference<Collection<User>> USERS_TYPE_REF =
    new ParameterizedTypeReference<>() {};  // Anonymous class captures generic type
```

### Declarative Client (Interface-Based)

```java
@Autowired
private DeclarativeUsersClient declarativeClient;

// Same operations, cleaner syntax
Collection<User> users = declarativeClient.users();
User user = declarativeClient.user(1);
```

**Adding New Endpoints:**
```java
public interface DeclarativeUsersClient {
    @GetExchange("/users")
    Collection<User> users();

    @GetExchange("/users/{id}")
    User user(@PathVariable int id);

    // Add more endpoints easily:
    @PostExchange("/users")
    User createUser(@RequestBody User user);

    @DeleteExchange("/users/{id}")
    void deleteUser(@PathVariable int id);
}
```

---

## HTTP API Endpoints

### GET All Users
```bash
curl http://localhost:8080/api/users
```

### GET Single User
```bash
curl http://localhost:8080/api/users/1
```

### Search Users
```bash
curl "http://localhost:8080/api/users/search?name=Leanne"
```

### POST Create User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"id": 100, "name": "Test User", "username": "testuser", "email": "test@example.com"}'
```

### DELETE User
```bash
curl -X DELETE http://localhost:8080/api/users/1
```

---

## HATEOAS Navigation

HATEOAS APIs are self-documenting. Start at the root and follow links.

### Entry Point
```bash
curl http://localhost:8080/api/hateoas/users
```

**Response:**
```json
{
  "_embedded": {
    "userList": [
      {
        "id": 1,
        "name": "Leanne Graham",
        "email": "Sincere@april.biz",
        "_links": {
          "self": { "href": "http://localhost:8080/api/hateoas/users/1" },
          "all": { "href": "http://localhost:8080/api/hateoas/users" },
          "posts": { "href": "http://localhost:8080/api/hateoas/users/1/posts" }
        }
      }
    ]
  },
  "_links": {
    "self": { "href": "http://localhost:8080/api/hateoas/users" }
  }
}
```

### Following Links

```bash
# Get single user (follow "self" link)
curl http://localhost:8080/api/hateoas/users/1

# Get user's posts (follow "posts" link)
curl http://localhost:8080/api/hateoas/users/1/posts
```

### Benefits for Clients

```javascript
// Client code doesn't need hardcoded URLs
async function getUser(id) {
  const response = await fetch(`/api/hateoas/users/${id}`);
  const user = await response.json();

  // Navigate using links
  if (user._links.posts) {
    const posts = await fetch(user._links.posts.href);
  }

  // UI can be driven by available links
  showDeleteButton(!!user._links.delete);
}
```

---

## GraphQL Operations

### Using GraphiQL (Browser)

1. Navigate to http://localhost:8080/graphiql
2. Write queries in the left panel
3. Click Play to execute

### Sample Queries

**Fetch All Users (selective fields):**
```graphql
query {
  users {
    id
    name
    email
  }
}
```

**Fetch User with Nested Data:**
```graphql
query {
  user(id: 1) {
    id
    name
    email
    address {
      street
      city
      geo {
        lat
        lng
      }
    }
    company {
      name
      catchPhrase
    }
  }
}
```

**Search Users:**
```graphql
query {
  searchUsers(name: "Leanne") {
    id
    name
    username
  }
}
```

### Mutations

**Create User:**
```graphql
mutation {
  createUser(input: {
    name: "New User"
    username: "newuser"
    email: "new@example.com"
  }) {
    id
    name
  }
}
```

**Delete User:**
```graphql
mutation {
  deleteUser(id: 1)
}
```

### Using cURL

```bash
# Query
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "{ users { id name email } }"}'

# With variables
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query GetUser($id: Int!) { user(id: $id) { name email } }",
    "variables": { "id": 1 }
  }'
```

---

## gRPC Services

### Install grpcurl

```bash
# macOS
brew install grpcurl

# Linux
go install github.com/fullstorydev/grpcurl/cmd/grpcurl@latest

# Windows (via scoop)
scoop install grpcurl
```

### List Services

```bash
grpcurl -plaintext localhost:9090 list
# Output: com.example.web.grpc.UserService

grpcurl -plaintext localhost:9090 list com.example.web.grpc.UserService
# Output:
# com.example.web.grpc.UserService.CreateUser
# com.example.web.grpc.UserService.DeleteUser
# com.example.web.grpc.UserService.GetAllUsers
# com.example.web.grpc.UserService.GetUser
# com.example.web.grpc.UserService.StreamUsers
```

### Call Methods

**Get All Users:**
```bash
grpcurl -plaintext localhost:9090 com.example.web.grpc.UserService/GetAllUsers
```

**Get Single User:**
```bash
grpcurl -plaintext -d '{"id": 1}' localhost:9090 com.example.web.grpc.UserService/GetUser
```

**Create User:**
```bash
grpcurl -plaintext -d '{
  "name": "gRPC User",
  "username": "grpcuser",
  "email": "grpc@example.com"
}' localhost:9090 com.example.web.grpc.UserService/CreateUser
```

**Stream Users (one at a time):**
```bash
grpcurl -plaintext localhost:9090 com.example.web.grpc.UserService/StreamUsers
```

### Programmatic gRPC Client

```java
// Create channel
ManagedChannel channel = ManagedChannelBuilder
    .forAddress("localhost", 9090)
    .usePlaintext()
    .build();

// Create stub
UserServiceGrpc.UserServiceBlockingStub stub =
    UserServiceGrpc.newBlockingStub(channel);

// Call service
Users users = stub.getAllUsers(Empty.getDefaultInstance());
users.getUsersList().forEach(System.out::println);

// Clean up
channel.shutdown();
```

---

## Server-Side Rendering

### Thymeleaf Pages

| URL | Description |
|-----|-------------|
| `/users` | User directory table |
| `/users/{id}` | User detail page |
| `/users/about` | About page |

### Thymeleaf Syntax Examples

**Iteration:**
```html
<tr th:each="user : ${users}">
  <td th:text="${user.id}">1</td>
  <td th:text="${user.name}">Name</td>
</tr>
```

**Conditionals:**
```html
<span th:if="${user.address != null}">
  <span th:text="${user.address.city}">City</span>
</span>
<span th:if="${user.address == null}">N/A</span>
```

**Links:**
```html
<a th:href="@{/users/{id}(id=${user.id})}">View Details</a>
```

**Null-safe:**
```html
<p th:text="${user.phone} ?: 'N/A'">Phone</p>
```

---

## Common Patterns

### Bean Qualification

When multiple beans of same type exist:

```java
// Option 1: Custom annotation
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Qualifier
public @interface ExternalApi {}

// Usage
@Bean @ExternalApi
RestClient externalApiRestClient(...) { ... }

public MyService(@ExternalApi RestClient client) { ... }
```

### Virtual Threads

Enable for better I/O performance:
```properties
spring.threads.virtual.enabled=true
```

### GraphQL N+1 Prevention

```java
// Bad: Called N times (once per user)
@SchemaMapping
public Address address(User user) { ... }

// Good: Called once with all users
@BatchMapping
public Map<User, Address> address(List<User> users) {
    // Single batch operation
}
```

### Error Handling

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(404)
            .body(new ErrorResponse(ex.getMessage()));
    }
}
```

---

## Troubleshooting

### gRPC Not Starting

Check if port 9090 is available:
```bash
netstat -an | grep 9090
```

### GraphQL Schema Errors

Verify schema file location: `src/main/resources/graphql/users.graphqls`

### REST Client Connection Issues

Check external API availability:
```bash
curl https://jsonplaceholder.typicode.com/users
```

### Protobuf Compilation

Regenerate gRPC classes:
```bash
mvn clean compile
# Check target/generated-sources/protobuf/
```
