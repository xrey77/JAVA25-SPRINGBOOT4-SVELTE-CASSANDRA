package com.springboot4.microservice.cassandra.services;

import com.springboot4.microservice.cassandra.dto.MfaVerifyResponse;
import com.springboot4.microservice.cassandra.exceptions.MfaVerificationException;
import com.springboot4.microservice.cassandra.exceptions.UserNotFoundException;
import com.springboot4.microservice.cassandra.repositories.UserRepository;
import com.springboot4.microservice.cassandra.services.MfaService;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.util.UUID;

@Service
public class MfaService {

    // private final UserService userService;
    private final UserRepository userRepository;

    private final JmsClientService jmsClientService;
    private final GoogleAuthenticator gAuth = new GoogleAuthenticator();

    public MfaService(UserRepository userRepository, JmsClientService jmsClientService) {
        this.userRepository = userRepository;
        this.jmsClientService = jmsClientService;
    }

   public Mono<MfaVerifyResponse> verifyTotp(UUID userId, String rawOtp) {
        return userRepository.findById(userId)
            .switchIfEmpty(Mono.error(new UserNotFoundException(userId)))
            .flatMap(user -> {
                if (user.getSecret() == null) {
                    return Mono.error(new BadCredentialsException("Multi-Factor Authenticator is not enabled."));
                }

                // Offload blocking gAuth authorization to the boundedElastic thread pool
                return Mono.fromCallable(() -> {
                    int otp = Integer.parseInt(rawOtp);
                    return gAuth.authorize(user.getSecret(), otp);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(NumberFormatException.class, e -> 
                    new MfaVerificationException("Invalid OTP format.", HttpStatus.BAD_REQUEST)
                )
                .flatMap(isValid -> {
                    if (!isValid) {
                        return Mono.error(new BadCredentialsException("Invalid OTP code, please try again."));
                    }

                    // Offload blocking JMS call if JMS isn't natively reactive
                    return Mono.fromRunnable(() -> 
                        jmsClientService.sendMessage("otp-verification-events", user.getUsername() + " OTP Verified")
                    )
                    .subscribeOn(Schedulers.boundedElastic())
                    .then(Mono.just(new MfaVerifyResponse(user.getUsername(), "OTP code has been verified successfully.")));
                });
            });
    }
}