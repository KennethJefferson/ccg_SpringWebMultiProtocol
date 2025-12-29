# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2024-12-29

### Added

#### Core Application
- Spring Boot 3.4.1 application with Java 24 support
- Virtual threads enabled for efficient I/O operations
- DevTools for hot reload during development

#### REST Client (HTTP Consumer)
- `SimpleUsersClient` - Manual REST client using `RestClient`
- `DeclarativeUsersClient` - Interface-based declarative HTTP client
- `ParameterizedTypeReference` usage for generic collection types
- Custom `@ExternalApi` qualifier annotation for bean disambiguation
- `HttpServiceProxyFactory` configuration for declarative clients

#### Spring MVC Controllers
- `UsersController` - REST/JSON API for user operations
  - GET all users
  - GET single user by ID
  - Search users by name
  - POST create user
  - DELETE user
- `MvcController` - Server-side rendered HTML views
  - User listing page
  - User detail page
  - About page

#### HATEOAS (Hypermedia)
- `HateoasUsersController` - True RESTful API with hypermedia links
- `UserModelAssembler` - Reusable link assembly logic
- HAL (Hypertext Application Language) format support
- Self, collection, and related resource links
- API root endpoint for discovery

#### GraphQL
- Complete GraphQL schema (`users.graphqls`)
  - User, Address, Geo, Company types
  - Query operations: users, user, searchUsers
  - Mutation operations: createUser, deleteUser
- `GraphQLController` with resolvers
  - `@QueryMapping` for read operations
  - `@MutationMapping` for write operations
  - `@BatchMapping` for N+1 prevention
- GraphiQL explorer enabled at `/graphiql`

#### gRPC
- Protocol Buffer schema (`users.proto`)
  - Message types: User, Address, Geo, Company, Users
  - Request/Response messages
  - UserService with RPC methods
- `UsersGrpcService` implementation
  - GetAllUsers - Unary RPC
  - GetUser - Unary RPC
  - CreateUser - Unary RPC
  - DeleteUser - Unary RPC
  - StreamUsers - Server streaming RPC
- Maven protobuf plugin for code generation

#### Templates (Thymeleaf)
- `users.html` - User directory table with styling
- `user-detail.html` - Single user detail view
- `about.html` - Project information page
- Responsive CSS styling
- Endpoint navigation links

#### Domain Model
- `User` record with all JSONPlaceholder fields
- `Address` record with geo coordinates
- `Geo` record for latitude/longitude
- `Company` record for business info

#### Testing
- Integration tests for application context
- REST client functionality tests
- HTTP endpoint tests
- HATEOAS format verification
- MVC view rendering tests

#### Documentation
- Comprehensive README with quick start guide
- Detailed USAGE guide with examples
- Inline code documentation (Javadoc)
- Protocol-specific usage examples

### Technical Details

#### Dependencies
- `spring-boot-starter-web` - HTTP server and REST support
- `spring-boot-starter-hateoas` - Hypermedia support
- `spring-boot-starter-graphql` - GraphQL engine
- `spring-boot-starter-thymeleaf` - Template engine
- `spring-grpc-spring-boot-starter` - gRPC framework
- `spring-boot-devtools` - Development utilities

#### Configuration
- External API base URL configurable
- GraphQL endpoint and GraphiQL paths
- gRPC server port (9090)
- Thymeleaf cache settings
- Debug logging levels

---

## [Unreleased]

### Planned
- WebSocket support for real-time updates
- OpenAPI/Swagger documentation
- Security integration (OAuth2/JWT)
- Caching layer (Redis)
- Docker containerization
- Kubernetes deployment manifests
