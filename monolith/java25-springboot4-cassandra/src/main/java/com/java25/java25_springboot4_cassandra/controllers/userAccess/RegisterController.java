package com.java25.java25_springboot4_cassandra.controllers.userAccess;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.java25.java25_springboot4_cassandra.dto.RegisterDto;
import com.java25.java25_springboot4_cassandra.services.AuthService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
public class RegisterController {

	private final AuthService authService;
	private final JmsClientService jmsClientService;
		
	public RegisterController(AuthService authService, JmsClientService jmsClientService) {
		this.authService = authService;
		this.jmsClientService = jmsClientService;	
	}
			
    @PostMapping(path="/signup")	
	public Mono<ResponseEntity<Map<String, String>>> signUp(@RequestBody RegisterDto user) {

    	return authService.getUserEmail(user.getEmail())
    		    .flatMap(emailExist -> {
    		        if (emailExist) {

    		            return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT)
    		                .body(Map.of(
    		                    "message", "Email Address is already taken."
    		                )));

    		        } else {
    		        	
    		        	return authService.getUserInfo(user.getUsername())
    		        		    .flatMap(usernameExist -> {
    		        		        if (usernameExist) {
    		        		            return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT)
    		        		                .body(Map.of(
    		        		                    "message", "Username is already taken."
    		        		                )));
    		        		        } else {
    		        		        	
    		        		        	
									jmsClientService.sendMessage("registration-events", user.getUsername() + " account registered.");
    		        		        	
    		        		          return authService.registerUser(user)
    		        	              .thenReturn(ResponseEntity.status(HttpStatus.CREATED)
    		        	                  .body(Map.of("message", "You have registered successfully, please login now.")));
    		        		        	
    		        		        }});
    		        	
    		        }
    		    });
    	

	}
    
    
    
}