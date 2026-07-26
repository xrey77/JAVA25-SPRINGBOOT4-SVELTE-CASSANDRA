package com.springboot4.microservice.cassandra.dto;

import com.springboot4.microservice.cassandra.entities.User;
import java.util.UUID;

public record UserResponseDto(
    UUID id,
    String firstname,
    String lastname,
    String email,
    String mobile,
    String username,
    String userpic,
    String qrcodeurl,
    Integer isactivated,
    Integer isblocked,
    Integer mailtoken,
    String message
) {
    public static UserResponseDto fromEntity(User user, String message) {
        String qrCode = (user.getQrcodeurl() != null && !user.getQrcodeurl().isBlank()) 
                ? user.getQrcodeurl() 
                : null;
                
        return new UserResponseDto(
            user.getId(),
            user.getFirstname(),
            user.getLastname(),
            user.getEmail(),
            user.getMobile(),
            user.getUsername(),
            user.getUserpic(),
            qrCode,
            user.getIsactivated(),
            user.getIsblocked(),
            user.getMailtoken(),
            message
        );
    }
}