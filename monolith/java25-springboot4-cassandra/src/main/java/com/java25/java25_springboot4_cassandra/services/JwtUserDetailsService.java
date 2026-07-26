package com.java25.java25_springboot4_cassandra.services;

//import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.ReactiveUserDetailsPasswordService;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.java25.java25_springboot4_cassandra.entities.User;
import com.java25.java25_springboot4_cassandra.repositories.UserRepository;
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
        // Cassandra optimization: skip the 'findByUsername' read if the object is already a User entity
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
