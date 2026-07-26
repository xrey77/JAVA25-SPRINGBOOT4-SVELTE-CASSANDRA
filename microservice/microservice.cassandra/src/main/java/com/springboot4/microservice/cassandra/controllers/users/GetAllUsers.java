// controllers/GetAllUsers.java
package com.springboot4.microservice.cassandra.controllers.users;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot4.microservice.cassandra.dto.UserlistDto;
import com.springboot4.microservice.cassandra.services.UserService;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class GetAllUsers {

	private final UserService userService;
	
	public GetAllUsers(UserService userService) {
		this.userService = userService;
	}

	@GetMapping(path="/getallusers")
    public Flux<UserlistDto> getAllUsers() {
        return userService.getUsers();
    }	
	// @GetMapping(path="/getallusers")
	// public Flux<UserlistDto> getUsers() {
	// 	return userService.getAllUsers()
	// 			.doOnComplete(() -> jmsClientService.sendMessage("all-users-events", "Users retrieved"));
	// }
}
