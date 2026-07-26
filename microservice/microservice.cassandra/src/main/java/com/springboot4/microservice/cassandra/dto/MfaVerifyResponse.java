package com.springboot4.microservice.cassandra.dto;

import com.springboot4.microservice.cassandra.entities.User;

public record MfaVerifyResponse(
    String username,
    String message
) {
    public static MfaVerifyResponse fromEntity(User user, String message) {
        String username = (user != null) ? user.getUsername() : null;
                
        return new MfaVerifyResponse(
            username,
            message
        );
    }
}