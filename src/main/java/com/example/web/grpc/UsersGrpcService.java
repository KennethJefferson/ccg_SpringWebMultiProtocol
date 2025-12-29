package com.example.web.grpc;

import com.example.web.client.SimpleUsersClient;
import com.example.web.model.User;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.util.Collection;

/**
 * gRPC Service implementation for User operations.
 *
 * gRPC Concepts:
 * - Extends generated base class (UserServiceGrpc.UserServiceImplBase)
 * - Uses StreamObserver for response handling
 * - Binary protobuf serialization (faster than JSON)
 * - Runs on HTTP/2 (multiplexed, bidirectional)
 *
 * RPC Types:
 * - Unary: Single request → Single response
 * - Server streaming: Single request → Stream of responses
 * - Client streaming: Stream of requests → Single response
 * - Bidirectional: Stream of requests ↔ Stream of responses
 *
 * Note: This class extends the generated UserServiceGrpc.UserServiceImplBase
 * After running `mvn protobuf:compile protobuf:compile-custom`, the base class
 * will be available in target/generated-sources/protobuf/
 */
@GrpcService
public class UsersGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final SimpleUsersClient usersClient;

    public UsersGrpcService(SimpleUsersClient usersClient) {
        this.usersClient = usersClient;
    }

    /**
     * Unary RPC: Returns all users.
     *
     * gRPC call: UserService.GetAllUsers(Empty)
     *
     * @param request Empty request (no parameters needed)
     * @param responseObserver Observer to send response
     */
    @Override
    public void getAllUsers(Empty request, StreamObserver<Users> responseObserver) {
        Collection<User> users = usersClient.users();

        // Convert domain objects to protobuf messages
        Users.Builder usersBuilder = Users.newBuilder();
        for (User user : users) {
            usersBuilder.addUsers(toProtoUser(user));
        }

        // Send response and complete
        responseObserver.onNext(usersBuilder.build());
        responseObserver.onCompleted();
    }

    /**
     * Unary RPC: Returns a single user by ID.
     *
     * @param request Request containing user ID
     * @param responseObserver Observer to send response
     */
    @Override
    public void getUser(GetUserRequest request, StreamObserver<com.example.web.grpc.User> responseObserver) {
        User user = usersClient.user(request.getId());

        responseObserver.onNext(toProtoUser(user));
        responseObserver.onCompleted();
    }

    /**
     * Unary RPC: Creates a new user.
     *
     * @param request User creation request
     * @param responseObserver Observer to send response
     */
    @Override
    public void createUser(CreateUserRequest request, StreamObserver<com.example.web.grpc.User> responseObserver) {
        System.out.println("gRPC: Creating user " + request.getName());

        // Demo: Create with generated ID
        com.example.web.grpc.User protoUser = com.example.web.grpc.User.newBuilder()
                .setId((int) (Math.random() * 1000) + 100)
                .setName(request.getName())
                .setUsername(request.getUsername())
                .setEmail(request.getEmail())
                .setPhone(request.getPhone())
                .setWebsite(request.getWebsite())
                .build();

        responseObserver.onNext(protoUser);
        responseObserver.onCompleted();
    }

    /**
     * Unary RPC: Deletes a user.
     *
     * @param request Delete request with user ID
     * @param responseObserver Observer to send response
     */
    @Override
    public void deleteUser(DeleteUserRequest request, StreamObserver<DeleteUserResponse> responseObserver) {
        System.out.println("gRPC: Deleting user " + request.getId());

        DeleteUserResponse response = DeleteUserResponse.newBuilder()
                .setSuccess(true)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Server streaming RPC: Streams all users one at a time.
     *
     * Demonstrates streaming pattern:
     * - Client sends single request
     * - Server sends multiple responses
     * - Useful for large datasets or real-time updates
     *
     * @param request Empty request
     * @param responseObserver Observer to stream responses
     */
    @Override
    public void streamUsers(Empty request, StreamObserver<com.example.web.grpc.User> responseObserver) {
        Collection<User> users = usersClient.users();

        // Stream each user individually
        for (User user : users) {
            responseObserver.onNext(toProtoUser(user));

            // Optional: Add delay to demonstrate streaming
            // Thread.sleep(100);
        }

        responseObserver.onCompleted();
    }

    // ==================== HELPER METHODS ====================

    /**
     * Converts domain User to protobuf User message.
     *
     * Note: We must use the generated builder pattern because
     * protobuf messages are immutable once built.
     *
     * @param user Domain user object
     * @return Protobuf User message
     */
    private com.example.web.grpc.User toProtoUser(User user) {
        com.example.web.grpc.User.Builder builder = com.example.web.grpc.User.newBuilder()
                .setId(user.id())
                .setName(user.name())
                .setUsername(user.username())
                .setEmail(user.email());

        // Handle nullable fields
        if (user.phone() != null) {
            builder.setPhone(user.phone());
        }
        if (user.website() != null) {
            builder.setWebsite(user.website());
        }

        // Handle nested objects
        if (user.address() != null) {
            builder.setAddress(toProtoAddress(user.address()));
        }
        if (user.company() != null) {
            builder.setCompany(toProtoCompany(user.company()));
        }

        return builder.build();
    }

    /**
     * Converts domain Address to protobuf Address message.
     */
    private Address toProtoAddress(com.example.web.model.Address address) {
        Address.Builder builder = Address.newBuilder();

        if (address.street() != null) builder.setStreet(address.street());
        if (address.suite() != null) builder.setSuite(address.suite());
        if (address.city() != null) builder.setCity(address.city());
        if (address.zipcode() != null) builder.setZipcode(address.zipcode());

        if (address.geo() != null) {
            builder.setGeo(Geo.newBuilder()
                    .setLat(address.geo().lat())
                    .setLng(address.geo().lng())
                    .build());
        }

        return builder.build();
    }

    /**
     * Converts domain Company to protobuf Company message.
     */
    private Company toProtoCompany(com.example.web.model.Company company) {
        Company.Builder builder = Company.newBuilder();

        if (company.name() != null) builder.setName(company.name());
        if (company.catchPhrase() != null) builder.setCatchPhrase(company.catchPhrase());
        if (company.bs() != null) builder.setBs(company.bs());

        return builder.build();
    }
}
