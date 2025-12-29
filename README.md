# Spring Web Multi-Protocol Demo

A comprehensive Spring Boot application demonstrating **multiple web programming paradigms** in a single project:

- **REST Client** (declarative interfaces)
- **Spring MVC Controllers**
- **Thymeleaf Templates** (server-side rendering)
- **HATEOAS Hypermedia** (true RESTful APIs)
- **GraphQL Endpoints**
- **gRPC Services**

## 🚀 Quick Start

### Prerequisites

- Java 24 (or 21+)
- Maven 3.9+
- (Optional) grpcurl for gRPC testing

### Build and Run

```bash
# Clone and navigate to project
cd Project_SpringWebMultiProtocol

# Build (includes protobuf compilation for gRPC)
mvn clean package

# Run the application
mvn spring-boot:run
```

### Access Points

| Protocol | URL | Description |
|----------|-----|-------------|
| HTML (Thymeleaf) | http://localhost:8080/users | Server-rendered user directory |
| REST/JSON | http://localhost:8080/api/users | Standard HTTP API |
| HATEOAS | http://localhost:8080/api/hateoas/users | Hypermedia-enabled REST |
| GraphQL | http://localhost:8080/graphql | GraphQL endpoint |
| GraphiQL | http://localhost:8080/graphiql | Interactive GraphQL explorer |
| gRPC | localhost:9090 | Binary gRPC service |

## 📡 Protocol Deep Dive

### 1. REST Client (HTTP Consumer)

Demonstrates two approaches to consuming external HTTP APIs:

#### Simple (Manual) Client
```java
// Uses RestClient directly with ParameterizedTypeReference
public Collection<User> users() {
    return restClient.get()
        .uri("/users")
        .retrieve()
        .body(new ParameterizedTypeReference<Collection<User>>() {});
}
```

#### Declarative (Interface-Based) Client
```java
// Clean interface with @GetExchange annotations
public interface DeclarativeUsersClient {
    @GetExchange("/users")
    Collection<User> users();

    @GetExchange("/users/{id}")
    User user(@PathVariable int id);
}
```

**Key Concept:** `ParameterizedTypeReference` works around Java's type erasure by capturing generic type information through anonymous subclass inheritance.

### 2. Spring MVC (HTTP Provider)

Standard controller with `@RestController`:
```java
@RestController
@RequestMapping("/api/users")
public class UsersController {
    @GetMapping
    public Collection<User> getAllUsers() { ... }

    @GetMapping("/{id}")
    public User getUser(@PathVariable int id) { ... }
}
```

### 3. Thymeleaf (Server-Side Rendering)

MVC controller returning view names:
```java
@Controller
@RequestMapping("/users")
public class MvcController {
    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", usersClient.users());
        return "users"; // → templates/users.html
    }
}
```

### 4. HATEOAS (Hypermedia)

True RESTful APIs with navigable links:
```java
@GetMapping("/{id}")
public EntityModel<User> getUser(@PathVariable int id) {
    return EntityModel.of(user,
        linkTo(methodOn(HateoasUsersController.class).getUser(id)).withSelfRel(),
        linkTo(methodOn(HateoasUsersController.class).getAllUsers()).withRel("all")
    );
}
```

**Response (HAL format):**
```json
{
  "id": 1,
  "name": "Leanne Graham",
  "_links": {
    "self": { "href": "http://localhost:8080/api/hateoas/users/1" },
    "all": { "href": "http://localhost:8080/api/hateoas/users" }
  }
}
```

### 5. GraphQL

Schema-first with selective field fetching:

**Schema (`users.graphqls`):**
```graphql
type Query {
    users: [User!]!
    user(id: Int!): User
}

type User {
    id: Int!
    name: String!
    address: Address
}
```

**Controller with batch mapping (N+1 prevention):**
```java
@QueryMapping
public Collection<User> users() { ... }

@BatchMapping
public Map<User, Address> address(List<User> users) {
    // Single batch call instead of N individual calls
}
```

**Sample Query:**
```graphql
query {
  users {
    id
    name
    address { city }
  }
}
```

### 6. gRPC

High-performance binary protocol:

**Proto Definition:**
```protobuf
service UserService {
    rpc GetAllUsers(google.protobuf.Empty) returns (Users);
    rpc GetUser(GetUserRequest) returns (User);
    rpc StreamUsers(google.protobuf.Empty) returns (stream User);
}
```

**Testing with grpcurl:**
```bash
grpcurl -plaintext localhost:9090 com.example.web.grpc.UserService/GetAllUsers
```

## 🏗️ Project Structure

```
src/main/java/com/example/web/
├── SpringWebMultiProtocolApplication.java  # Main application
├── client/
│   ├── SimpleUsersClient.java              # Manual REST client
│   └── DeclarativeUsersClient.java         # Interface-based client
├── config/
│   └── WebConfiguration.java               # REST client beans
├── controller/
│   ├── UsersController.java                # REST/JSON API
│   └── MvcController.java                  # HTML views
├── hateoas/
│   ├── HateoasUsersController.java         # HATEOAS API
│   └── UserModelAssembler.java             # Link assembler
├── graphql/
│   └── GraphQLController.java              # GraphQL resolvers
├── grpc/
│   └── UsersGrpcService.java               # gRPC service impl
└── model/
    ├── User.java                           # Domain records
    ├── Address.java
    ├── Geo.java
    └── Company.java

src/main/resources/
├── application.properties                   # Configuration
├── templates/                               # Thymeleaf HTML
│   ├── users.html
│   ├── user-detail.html
│   └── about.html
└── graphql/
    └── users.graphqls                       # GraphQL schema

src/main/proto/
└── users.proto                              # gRPC/Protobuf schema
```

## 🔧 Configuration

Key settings in `application.properties`:

```properties
# Virtual threads for efficient I/O
spring.threads.virtual.enabled=true

# External API
external.api.base-url=https://jsonplaceholder.typicode.com

# GraphQL
spring.graphql.graphiql.enabled=true
spring.graphql.graphiql.path=/graphiql

# gRPC
spring.grpc.server.port=9090
```

## 📚 Key Learnings

1. **ParameterizedTypeReference**: Captures generic types at runtime despite Java's type erasure
2. **Bean Qualifiers**: Disambiguate multiple beans of the same type with `@Qualifier` or custom annotations
3. **HATEOAS Benefits**: Self-documenting APIs, evolvable URLs, state-driven clients
4. **GraphQL BatchMapping**: Prevents N+1 query problem by batching related data fetches
5. **gRPC Streaming**: Efficient for large datasets or real-time updates
6. **Virtual Threads**: Enable with one property for better I/O-bound performance

## 🧪 Testing

```bash
# Run all tests
mvn test

# Test REST API
curl http://localhost:8080/api/users

# Test HATEOAS
curl http://localhost:8080/api/hateoas/users

# Test GraphQL
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "{ users { id name } }"}'

# Test gRPC
grpcurl -plaintext localhost:9090 list
grpcurl -plaintext localhost:9090 com.example.web.grpc.UserService/GetAllUsers
```

## 📖 Course Reference

This project is based on **Enterprise Java - Spring Boot Fundamentals**, demonstrating web programming concepts from Day 1-2 sessions covering REST clients, Spring MVC, HATEOAS, GraphQL, and gRPC.

## 📄 License

Educational use - part of Spring Boot learning materials.
