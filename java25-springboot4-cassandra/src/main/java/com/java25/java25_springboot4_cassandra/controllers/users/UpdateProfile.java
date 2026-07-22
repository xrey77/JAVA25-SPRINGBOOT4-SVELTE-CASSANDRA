package com.java25.java25_springboot4_cassandra.controllers.users;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.java25.java25_springboot4_cassandra.dto.ProfileDto;
import com.java25.java25_springboot4_cassandra.services.UserService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;
import com.java25.java25_springboot4_cassandra.exceptions.ResourceNotFoundException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class UpdateProfile {

    private final UserService userService;
	private final JmsClientService jmsClientService;
    
    public UpdateProfile(UserService userService, JmsClientService jmsClientService) {
        this.userService = userService;
		this.jmsClientService = jmsClientService;
    }
		
    @PatchMapping(path="/updateprofile/{id}")
    public Mono<ResponseEntity<Map<String, Object>>> profileUpdate(@RequestBody ProfileDto profileDto, @PathVariable UUID id) {        
        return userService.getUserById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("User with ID " + id + " not found.")))
                .flatMap(user -> userService.updateUserProfile(id, profileDto)
                    .then(Mono.fromCallable(() -> {
                        jmsClientService.sendMessage("profile-update-events", user.getUsername() + " profile updated");
                        Map<String, Object> response = new LinkedHashMap<>();
                        response.put("message", "You have updated your profile successfully.");
                        return ResponseEntity.ok(response);
                    })))
	            .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
	                .body(Map.of("message", "User with ID " + id + " not found."))))
	            .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(Map.of("message", e.getMessage()))));

    }    
}



// package com.java25.java25_springboot4_cassandra.controllers.users;

// import java.util.LinkedHashMap;
// import java.util.Map;
// import java.util.UUID;

// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.PatchMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
// import com.java25.java25_springboot4_cassandra.dto.ProfileDto;
// import com.java25.java25_springboot4_cassandra.services.UserService;
// import reactor.core.publisher.Mono;

// @RestController
// @RequestMapping("/api")
// public class UpdateProfile {

// 	private final UserService userService;
	
// 	public UpdateProfile(UserService userService) {
// 		this.userService = userService;
// 	}
	
// 	@PatchMapping(path="/updateprofile/{id}")
// 	public Mono<ResponseEntity<Object>>  profileUpdate(@RequestBody ProfileDto profileDto, @PathVariable UUID id) {		
// 	    return userService.getUserById(id)
// 	            .flatMap(user -> userService.updateUserProfile(id, profileDto)
// 	                .then(Mono.fromCallable(() -> {
// 	                    Map<String, Object> response = new LinkedHashMap<>();
// 	                    response.put("message", "You have updated your profile successfully.");
// 	                    return ResponseEntity.ok((Object) response);
// 	                })))
// 	            .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
// 	                .body(Map.of("message", "User with ID " + id + " not found."))))
// 	            .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
// 	                .body(Map.of("message", e.getMessage()))));
		
// 	}	
// }