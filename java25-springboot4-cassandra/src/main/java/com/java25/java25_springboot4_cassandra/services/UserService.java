package com.java25.java25_springboot4_cassandra.services;

import java.util.UUID;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.java25.java25_springboot4_cassandra.dto.ProfileDto;
import com.java25.java25_springboot4_cassandra.dto.UserlistDto;
import com.java25.java25_springboot4_cassandra.entities.User;
import com.java25.java25_springboot4_cassandra.repositories.UserRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

@ResponseStatus(HttpStatus.NOT_FOUND)
class UserNotFoundException extends RuntimeException {
    private static final long serialVersionUID = -414481884560828255L;

	public UserNotFoundException(UUID id) {
        super("User not found with id: " + id);
    }
}

@Service
public class UserService {

	private final UserRepository userRepository;
	private final ModelMapper modelMapper;
	private final PasswordEncoder passwordEncoder;
	
	@Autowired
	public UserService(
			UserRepository userRepository,
			TwoFactorAuthService twoFactorAuthService,
			PasswordEncoder passwordEncoder,
			ModelMapper modelMapper) {
		this.userRepository = userRepository;
		this.modelMapper = modelMapper;
		this.passwordEncoder = passwordEncoder;
	}			
	
	public Mono<User> getUserById(UUID id) {
	    return userRepository.findById(id)
	            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
	}
	
    public Flux<UserlistDto> getAllUsers() {
        return userRepository.findAll()
                .map(user -> modelMapper.map(user, UserlistDto.class));
    }    
    	
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByUsername(username)
            .cast(UserDetails.class); 
    }
    
    public Mono<User> getUserinfo(String username) {
   	 return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found with username : " + username)));    	
   }
    
    public Mono<Boolean> findUserID(UUID id) {
        return userRepository.existsById(id);
    }    

    public Mono<User> changePassword(UUID id, String newPassword) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")))
                .flatMap(user -> {
                    user.setPassword(passwordEncoder.encode(newPassword));
                    return userRepository.save(user);
                });
    }
        
    
    public Mono<User> updateProfilepic(UUID id, String newfile) {
        return userRepository.findById(id)
            .switchIfEmpty(Mono.error(new RuntimeException("User not found with id: " + id)))
            .flatMap(user -> {
                user.setUserpic(newfile);
                return userRepository.save(user);
            });
    }        
    
    
    public Mono<User> enableMfa(UUID id, String secret, String qrcodebase64) {
        return userRepository.findById(id)
                // Fix: Pass Mono.error directly to switchIfEmpty
                .switchIfEmpty(Mono.error(() -> new UserNotFoundException(id)))
                .flatMap(user -> {
                    user.setSecret(secret);
                    user.setQrcodeurl(qrcodebase64);
                    return userRepository.save(user);
                });
    }    
        
    public Mono<User> disableMfa(UUID id) {
        return userRepository.findById(id)
                // Use specific exceptions for better status code mapping in WebFlux
                .switchIfEmpty(Mono.error(new UserNotFoundException(id))) 
                .flatMap(user -> {
                    user.setSecret(null);
                    user.setQrcodeurl(null);
                    return userRepository.save(user);
                });
    }
    
    public Mono<User> updateUserProfile(UUID id, ProfileDto profileDtls) {    	
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found with id: " + id)))
                .map(existingUser -> {
                    existingUser.setFirstname(profileDtls.getFirstname());
                    existingUser.setLastname(profileDtls.getLastname());
                    existingUser.setMobile(profileDtls.getMobile());
                    modelMapper.map(profileDtls, existingUser);
                    return existingUser;
                })
                .flatMap(userRepository::save);            	
    }    
}

