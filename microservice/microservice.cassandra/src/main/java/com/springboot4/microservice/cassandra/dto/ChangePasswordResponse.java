package com.springboot4.microservice.cassandra.dto;

public record ChangePasswordResponse(
    String message
) {
    public static ChangePasswordResponse fromEntity(String message) {
                
        return new ChangePasswordResponse(
            message
        );
    }
}