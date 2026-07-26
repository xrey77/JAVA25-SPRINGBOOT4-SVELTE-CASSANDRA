// controllers/RegisterController.java
package com.springboot4.microservice.cassandra.controllers.userAccess;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.springboot4.microservice.cassandra.dto.RegisterDto;
import com.springboot4.microservice.cassandra.helpers.ApiResponse;
import com.springboot4.microservice.cassandra.services.AuthenticationService;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
public class RegisterController {

    private final AuthenticationService authService;
        
    public RegisterController(AuthenticationService authService) {
        this.authService = authService; 
    }

    @PostMapping("/signup")    
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<Void>> registerUser(@RequestBody RegisterDto user) {
        return authService.registerUser(user)
                .then(Mono.just(ApiResponse.success("You have registered successfully, please login.")));
    }   
}