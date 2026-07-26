package com.java25.java25_springboot4_cassandra.controllers.users;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.java25.java25_springboot4_cassandra.services.UserService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class ChangePassword {

	private final UserService userService;
	private final JmsClientService jmsClientService;
	
	public ChangePassword(UserService userService, JmsClientService jmsClientService) {
		this.userService = userService;
		this.jmsClientService = jmsClientService;		
	}
	
	@PatchMapping(path="/changepassword/{id}")
	public Mono<ResponseEntity<Map<String, Object>>> changePassword(@RequestBody Map<String, String> jsonInput, @PathVariable java.util.UUID id) {
		String newPassword = jsonInput.get("password");

		return userService.changePassword(id, newPassword)
				.flatMap(updatedUser -> {
					jmsClientService.sendMessage("change-password-events", "User ID : " + id);
					
					return Mono.just(ResponseEntity.ok(Map.<String, Object>of(
							"message", "You have changed your password successfully."
					)));
				})
				.onErrorResume(ResponseStatusException.class, e -> 
					Mono.just(ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()))))
				.onErrorResume(e -> 
					Mono.just(ResponseEntity.internalServerError().body(Map.of("message", "An internal error occurred."))));
	}			
}