package com.springboot4.microservice.cassandra.controllers.users;

import java.util.UUID;
import org.springframework.web.bind.annotation.*;
import com.springboot4.microservice.cassandra.dto.ProfileDto;
import com.springboot4.microservice.cassandra.dto.UserResponseDto;
import com.springboot4.microservice.cassandra.services.UserService;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class UpdateProfile {

    private final UserService userService;
	
    public UpdateProfile(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/updateprofile/{id}")
    public Mono<UserResponseDto> updateProfile(@PathVariable UUID id, @RequestBody ProfileDto profileDto) {
        return userService.updateUserProfile(id, profileDto);
    }    

}