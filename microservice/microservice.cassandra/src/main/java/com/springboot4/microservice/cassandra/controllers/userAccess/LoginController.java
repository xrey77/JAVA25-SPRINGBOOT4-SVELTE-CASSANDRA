// controllers/LoginController.java
package com.springboot4.microservice.cassandra.controllers.userAccess;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot4.microservice.cassandra.dto.LoginDto;
import com.springboot4.microservice.cassandra.services.AuthenticationService;
import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
public class LoginController {

    private final AuthenticationService authService;

    public LoginController(AuthenticationService authService) { 
        this.authService = authService;
    }

    @PostMapping(path="/signin")
    public Mono<ResponseEntity<Map<String, Object>>> signIn(@Valid @RequestBody LoginDto loginDto) {
        return authService.authenticate(loginDto)
            .map(ResponseEntity::ok);
    }
}
