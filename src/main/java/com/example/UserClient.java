package com.example;

import java.util.Scanner;

import com.example.UserServiceProto.CreateUserRequest;
import com.example.UserServiceProto.UpdateUserRequest;
import com.example.UserServiceProto.User;
import com.example.UserServiceProto.UserRequest;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class UserClient {
    public static void main(String[] args) {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 8080)
                .usePlaintext()
                .build();

        UserServiceGrpc.UserServiceBlockingStub stub = UserServiceGrpc.newBlockingStub(channel);
        Scanner scanner = new Scanner(System.in);
        int choice=0;
        do{
       System.out.println();
        System.out.println("Choose operation: 1=Create, 2=Get, 3=Update, 4=Delete, 5=Exit");
        choice = scanner.nextInt();

        switch (choice) {
        case 1:
        	System.out.println("Enter name: ");
        	String tempName = scanner.next();
        	System.out.println("Enter Email id: ");
        	String tempEmail = scanner.next();
        	
        	long timeStart = System.nanoTime();
            User created = stub.createUser(CreateUserRequest.newBuilder()
                    .setName(tempName)
                    .setEmail(tempEmail)
                    .build());
            System.out.println("Created: " + created);
            long timeEnd = System.nanoTime();
            long timeDuration = (timeEnd-timeStart)/1_000_000;
            System.out.println("gRPC call took "+timeDuration+" ms");
            break;

        case 2:
        	System.out.print("Enter user ID to fetch: ");
            String idToFetch = scanner.next();
            long timeFetchStart = System.nanoTime();
            User fetched = stub.getUser(UserRequest.newBuilder().setId(idToFetch).build());
            System.out.println("Fetched: " + fetched);
            long timeFetchEnd = System.nanoTime();
            long timeFetchDuration = (timeFetchEnd-timeFetchStart)/1_000_000;
            System.out.println("gRPC call took "+timeFetchDuration+" ms");
            break;

        case 3:
        	System.out.print("Enter user ID to update: ");
            String idToUpdate = scanner.next();
            System.out.println("Enter updated name: ");
        	String tempUpdatedName = scanner.next();
        	System.out.println("Enter updated Email id: ");
        	String tempUpdatedEmail = scanner.next();
        	long timeUpdateStart = System.nanoTime();
            User updated = stub.updateUser(UpdateUserRequest.newBuilder()
                    .setId(idToUpdate)
                    .setName(tempUpdatedName)
                    .setEmail(tempUpdatedEmail)
                    .build());
            System.out.println("Updated: " + updated);
            long timeUpdateEnd = System.nanoTime();
            long timeUpdateDuration = (timeUpdateEnd-timeUpdateStart)/1_000_000;
            System.out.println("gRPC call took "+timeUpdateDuration+" ms");
            break;

        case 4:
        	System.out.println("Enter id to delete: ");
        	String tempId = scanner.next();
        	long timeDeleteStart = System.nanoTime();
            stub.deleteUser(UserRequest.newBuilder().setId(tempId).build());
            System.out.println("Deleted user with id "+tempId);
            long timeDeleteEnd = System.nanoTime();
            long timeDeleteDuration = (timeDeleteEnd-timeDeleteStart)/1_000_000;
            System.out.println("gRPC call took "+timeDeleteDuration+" ms");
            break;

    }
        }while(choice!=5);
        
        System.out.println("Exiting program...");
        channel.shutdown();
    }
}
