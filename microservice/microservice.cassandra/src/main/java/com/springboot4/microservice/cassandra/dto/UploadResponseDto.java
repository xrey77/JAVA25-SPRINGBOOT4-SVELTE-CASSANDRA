package com.springboot4.microservice.cassandra.dto;

import com.springboot4.microservice.cassandra.entities.User;

public record UploadResponseDto(
    String userpic,
    String message
) {
    public static UploadResponseDto fromEntity(User user, String message) {
        String userPic = (user.getUserpic() != null && !user.getUserpic().isBlank()) 
                ? user.getUserpic()
                : null;
                
        return new UploadResponseDto(
            userPic,
            message
        );
    }
}