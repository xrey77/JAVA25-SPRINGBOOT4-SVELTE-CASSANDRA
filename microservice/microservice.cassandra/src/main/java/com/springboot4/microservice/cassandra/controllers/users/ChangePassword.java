// controllers/ChangePassword.java
package com.springboot4.microservice.cassandra.controllers.users;

import java.util.UUID;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot4.microservice.cassandra.dto.ChangePasswordResponse;
import com.springboot4.microservice.cassandra.dto.PasswordDto;
import com.springboot4.microservice.cassandra.services.UserService;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class ChangePassword {

	private final UserService userService;
	
	public ChangePassword(UserService userService) {
		this.userService = userService;
	}
	
	@PatchMapping(path="/changeuserpassword/{id}")
    public Mono<ChangePasswordResponse> changePassword(@PathVariable UUID id, @RequestBody PasswordDto dto) {
        return userService.updatePassword(id, dto.getPassword());
    }
}