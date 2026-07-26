package com.java25.java25_springboot4_cassandra.controllers.userAccess;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.java25.java25_springboot4_cassandra.dto.MfaToken;
import com.java25.java25_springboot4_cassandra.services.UserService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import reactor.core.publisher.Mono;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@RestController
@RequestMapping("/api")
public class VerifyMfa {

    private final UserService userService;
	private final JmsClientService jmsClientService;

    public VerifyMfa(UserService userService, JmsClientService jmsClientService) {
        this.userService = userService;
		this.jmsClientService = jmsClientService;
    }

    @PatchMapping(path="/mfa/verifytotp/{id}")
    public Mono<ResponseEntity<Map<String, String>>> mfaVerifyTotp(
            @RequestBody MfaToken mfaToken, 
            @PathVariable UUID id) {

        return userService.getUserById(id)
            .flatMap(user -> {
                if (user.getSecret() == null) {
                    return Mono.just(createResponse("Multi-Factor Authenticator is not yet enabled.", HttpStatus.CONFLICT));
                }

                try {
                    int otp = Integer.parseInt(mfaToken.getOtp());
                    GoogleAuthenticator gAuth = new GoogleAuthenticator();
                    
                    if (gAuth.authorize(user.getSecret(), otp)) {
                        Map<String, String> body = new HashMap<>();
                        body.put("username", user.getUsername());
                        body.put("message", "OTP code has been verified successfully.");
                        jmsClientService.sendMessage("otp-verification-events", user.getUsername() + " OTP Verified");

                        return Mono.just(new ResponseEntity<>(body, HttpStatus.OK));
                    } else {
                        return Mono.just(createResponse("Invalid OTP code, please try again.", HttpStatus.CONFLICT));
                    }
                } catch (NumberFormatException e) {
                    return Mono.just(createResponse("Invalid OTP format.", HttpStatus.BAD_REQUEST));
                }
            })
            .switchIfEmpty(Mono.just(createResponse("User ID not found.", HttpStatus.NOT_FOUND)));
    }

    private ResponseEntity<Map<String, String>> createResponse(String message, HttpStatus status) {
        Map<String, String> map = new HashMap<>();
        map.put("message", message);
        return new ResponseEntity<>(map, status);
    }
}
