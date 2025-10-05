package com.example;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.example.UserServiceProto.CreateUserRequest;
import com.example.UserServiceProto.Empty;
import com.example.UserServiceProto.UpdateUserRequest;
import com.example.UserServiceProto.User;
import com.example.UserServiceProto.UserRequest;

public class UserServer {

    private Server server;

    public void start() throws IOException, InterruptedException {
        int port = 8080;
        server = ServerBuilder.forPort(port)
                .addService(new UserServiceImpl())
                .build()
                .start();

        System.out.println("Server started on port " + port);

        server.awaitTermination();
    }

    static class UserServiceImpl extends UserServiceGrpc.UserServiceImplBase {

        private final Map<String, User> users = new HashMap<>();

        @Override
        public void getUser(UserRequest request, StreamObserver<User> responseObserver) {
            User user = users.getOrDefault(request.getId(),
                    User.newBuilder().setId("0").setName("Unknown").setEmail("N/A").build());

            responseObserver.onNext(user);
            responseObserver.onCompleted();
        }

        @Override
        public void createUser(CreateUserRequest request, StreamObserver<User> responseObserver) {
            String id = String.valueOf(users.size() + 1);
            User user = User.newBuilder()
                    .setId(id)
                    .setName(request.getName())
                    .setEmail(request.getEmail())
                    .build();

            users.put(id, user);

            responseObserver.onNext(user);
            responseObserver.onCompleted();
        }

        @Override
        public void updateUser(UpdateUserRequest request, StreamObserver<User> responseObserver) {
            User updatedUser = User.newBuilder()
                    .setId(request.getId())
                    .setName(request.getName())
                    .setEmail(request.getEmail())
                    .build();

            users.put(request.getId(), updatedUser);

            responseObserver.onNext(updatedUser);
            responseObserver.onCompleted();
        }

        @Override
        public void deleteUser(UserRequest request, StreamObserver<Empty> responseObserver) {
            users.remove(request.getId());
            responseObserver.onNext(Empty.newBuilder().build());
            responseObserver.onCompleted();
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        new UserServer().start();
    }
}
