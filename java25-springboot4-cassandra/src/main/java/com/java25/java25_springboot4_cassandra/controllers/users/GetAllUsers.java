package com.java25.java25_springboot4_cassandra.controllers.users;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.java25.java25_springboot4_cassandra.dto.UserlistDto;
import com.java25.java25_springboot4_cassandra.services.UserService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class GetAllUsers {

	private final UserService userService;
	private final JmsClientService jmsClientService;

	public GetAllUsers(UserService userService, JmsClientService jmsClientService) {
		this.userService = userService;
		this.jmsClientService = jmsClientService;
	}
	
	@GetMapping(path="/getallusers")
	public Flux<UserlistDto> getUsers() {
		return userService.getAllUsers()
				.doOnComplete(() -> jmsClientService.sendMessage("all-users-events", "Users retrieved"));
	}
}
