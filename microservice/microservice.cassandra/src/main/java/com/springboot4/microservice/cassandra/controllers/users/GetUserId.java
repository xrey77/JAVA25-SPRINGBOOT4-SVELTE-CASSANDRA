//  controllers/GetAllUsers.java
package com.springboot4.microservice.cassandra.controllers.users;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot4.microservice.cassandra.dto.UserResponseDto;
import com.springboot4.microservice.cassandra.services.UserService;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class GetUserId {

	private final UserService userService;

	public GetUserId(UserService userService) {
		this.userService = userService;
	}

    @GetMapping("/{id}")
    public Mono<UserResponseDto> getUserById(@PathVariable UUID id) {
        return userService.getUserById(id);
    }
    
}
