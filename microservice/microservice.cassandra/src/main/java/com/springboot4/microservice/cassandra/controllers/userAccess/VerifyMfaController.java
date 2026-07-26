// controllers/VerifyMfa.java
package com.springboot4.microservice.cassandra.controllers.userAccess;

import com.springboot4.microservice.cassandra.dto.MfaTokenRequest;
import com.springboot4.microservice.cassandra.dto.MfaVerifyResponse;
import com.springboot4.microservice.cassandra.services.MfaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/mfa")
public class VerifyMfaController {

    private final MfaService mfaService;

    public VerifyMfaController(MfaService mfaService) {
        this.mfaService = mfaService;
    }

    @PatchMapping("/verifytotp/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Mono<MfaVerifyResponse> verifyTotp(
            @PathVariable UUID id,
            @Valid @RequestBody MfaTokenRequest request) {

        return mfaService.verifyTotp(id, request.getOtp());
    }
}