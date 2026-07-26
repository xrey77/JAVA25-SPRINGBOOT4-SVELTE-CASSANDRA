// controllers/ActivateMfa.java
package com.springboot4.microservice.cassandra.controllers.userAccess;

import java.util.UUID;
import com.springboot4.microservice.cassandra.services.UserService;
import com.springboot4.microservice.cassandra.dto.MfaResponseDto;
import reactor.core.publisher.Mono;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ActivateMfa {

    private final UserService userService;

    public ActivateMfa(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/mfa/enable/{id}")
    public Mono<ResponseEntity<MfaResponseDto>> enableMfa(@PathVariable UUID id) {
        return userService.enableMfa(id)
            .map(mfaResponseDto -> ResponseEntity.ok(mfaResponseDto));              
    }    

    @PatchMapping("/mfa/disable/{id}")
    public Mono<ResponseEntity<MfaResponseDto>> disableMfa(@PathVariable UUID id) {
        return userService.disableMfa(id)
                .then(Mono.just(ResponseEntity.ok(new MfaResponseDto(null, "Multi-Factor Authenticator has been disabled."))));
    }
}




