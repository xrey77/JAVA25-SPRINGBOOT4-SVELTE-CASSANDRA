package com.springboot4.microservice.cassandra.services;

import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.ReactiveUserDetailsPasswordService;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import com.springboot4.microservice.cassandra.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.springboot4.microservice.cassandra.entities.User;
import reactor.core.publisher.Mono;


@Service
@Primary
public class JwtUserDetailsService implements ReactiveUserDetailsService, ReactiveUserDetailsPasswordService {

    private final UserRepository userRepository;

    public JwtUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(() -> new UsernameNotFoundException("User not found: " + username)))
                .cast(UserDetails.class);
    }

    @Override
    public Mono<UserDetails> updatePassword(UserDetails user, String newPassword) {
        if (user instanceof User entity) {
            entity.setPassword(newPassword);
            return userRepository.save(entity).cast(UserDetails.class);
        }
        
        // Fallback for cases where 'user' is just a UserDetails proxy
        return userRepository.findByUsername(user.getUsername())
                .flatMap(u -> {
                    u.setPassword(newPassword);
                    return userRepository.save(u);
                })
                .cast(UserDetails.class);
    }
}
