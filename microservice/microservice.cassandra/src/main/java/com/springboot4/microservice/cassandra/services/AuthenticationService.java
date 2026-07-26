// services/AuthenticationService.java
package com.springboot4.microservice.cassandra.services;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.springboot4.microservice.cassandra.dto.LoginDto;
import com.springboot4.microservice.cassandra.dto.RegisterDto;
import com.springboot4.microservice.cassandra.entities.Role;
import com.springboot4.microservice.cassandra.entities.User;
import com.springboot4.microservice.cassandra.helpers.ApiResponse;
import com.springboot4.microservice.cassandra.repositories.RoleRepository;
import com.springboot4.microservice.cassandra.repositories.UserRepository;
import com.springboot4.microservice.cassandra.services.JwtService;
import com.springboot4.microservice.cassandra.services.UserService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class AuthenticationService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository; 
    private final UserService userService;    
    private final JwtService jwtService;    
    private final PasswordEncoder passwordEncoder;
    private final JmsClientService jmsClientService;

    // Standard Default Role ID constant (or fetch from DB/Config) - ROLE_USER
    private static final String DEFAULT_ROLE_USER_ID = "e886a4b7-43fe-44e5-a973-95b152daa380";

    public AuthenticationService(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserService userService,
            JmsClientService jmsClientService
    ) { 
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;        
        this.userService = userService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.jmsClientService = jmsClientService;        
    }

    public Mono<Map<String, Object>> authenticate(LoginDto loginDto) {
        return userService.getUserinfo(loginDto.getUsername())
            .switchIfEmpty(Mono.error(new BadCredentialsException("Invalid username or password")))
            .flatMap(user -> Mono.fromCallable(() -> passwordEncoder.matches(loginDto.getPassword(), user.getPassword()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(matches -> {
                    if (!matches) {
                        return Mono.error(new BadCredentialsException("Invalid username or password"));
                    }
                    return Mono.just(user);
                })
            )
            .flatMap(user -> {
                String token = jwtService.generateToken2(user);
                return getRolename(user.getRoleIds())
                    .defaultIfEmpty("ROLE_USER")
                    .flatMap(roleName -> {
                        Map<String, Object> response = buildLoginResponse(user, token, roleName);

                        // Asynchronously send message off the event loop
                        return Mono.fromRunnable(() -> jmsClientService.sendMessage("LOGIN-EVENT", user.getUsername()))
                            .subscribeOn(Schedulers.boundedElastic())
                            .thenReturn(response);
                    });
            });
    }

    public Mono<ApiResponse<Void>> registerUser(RegisterDto user) {
        return userService.existsByEmail(user.getEmail())
            .flatMap(emailExists -> Boolean.TRUE.equals(emailExists) 
                ? Mono.<Boolean>error(new BadCredentialsException("Email Address is already taken."))
                : userService.existsByUsername(user.getUsername())
            )
            .flatMap(usernameExists -> Boolean.TRUE.equals(usernameExists)
                ? Mono.<User>error(new BadCredentialsException("Username is already taken."))
                : saveAndNotify(user)
            )
            .map(savedUser -> ApiResponse.success("User registered successfully"));
    }    

    private Mono<User> saveAndNotify(RegisterDto userDto) {
        // Offload password hashing to boundedElastic
        return Mono.fromCallable(() -> passwordEncoder.encode(userDto.getPassword()))
            .subscribeOn(Schedulers.boundedElastic())
            .flatMap(encodedPassword -> {
                User user = new User();        
                user.setId(UUID.randomUUID());
                user.setRoleIds(Set.of(DEFAULT_ROLE_USER_ID));                  
                user.setFirstname(userDto.getFirstname());
                user.setLastname(userDto.getLastname());
                user.setEmail(userDto.getEmail());
                user.setMobile(userDto.getMobile());
                user.setUsername(userDto.getUsername());
                user.setPassword(encodedPassword);   
                user.setIsactivated(1);
                user.setIsblocked(0);
                user.setMailtoken(0);
                user.setUserpic("pix.png");
                user.setSecret("");
                user.setQrcodeurl("");

                return userRepository.save(user);
            })
            // Execute JMS call reactively & asynchronously off-thread
            .flatMap(savedUser -> 
                Mono.fromRunnable(() -> jmsClientService.sendMessage("user-exchange-topic", "REGISTERED"))
                    .subscribeOn(Schedulers.boundedElastic())
                    .thenReturn(savedUser)
            );
    }

    public Mono<Boolean> getUserEmail(String email) {
        return userRepository.existsByEmail(email);
    }


    public Mono<String> getRolename(Set<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Mono.just("ROLE_USER");
        }

        return Flux.fromIterable(roleIds)
            .flatMap(roleRepository::findById)
            .map(Role::getName)
            .collectList()
            .map(roleNames -> roleNames.isEmpty() 
                ? "ROLE_USER" 
                : String.join(", ", roleNames));
    }

    private Map<String, Object> buildLoginResponse(User user, String token, String roleName) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("firstname", user.getFirstname());
        response.put("lastname", user.getLastname());
        response.put("email", user.getEmail());
        response.put("mobile", user.getMobile());
        response.put("username", user.getUsername());
        response.put("userpic", user.getUserpic());
        response.put("isactivated", user.getIsactivated());
        response.put("isblocked", user.getIsblocked());
        response.put("qrcodeurl", (user.getQrcodeurl() == null || user.getQrcodeurl().isEmpty()) ? null : user.getQrcodeurl());
        response.put("token", token);
        response.put("roles", roleName);
        response.put("message", "You have logged-in successfully");
        return response;
    }
}





