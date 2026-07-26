package com.springboot4.microservice.cassandra.dto;

import com.springboot4.microservice.cassandra.entities.User;

public record MfaResponseDto(
    String qrcodeurl,
    String message
) {
    public static MfaResponseDto fromEntity(User user, String message) {
        String qrCode = (user.getQrcodeurl() != null && !user.getQrcodeurl().isBlank()) 
                ? user.getQrcodeurl() 
                : null;
                
        return new MfaResponseDto(
            qrCode,
            message
        );
    }
}