package com.java25.java25_springboot4_cassandra.services;

import java.util.Set;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.java25.java25_springboot4_cassandra.dto.RegisterDto;
import com.java25.java25_springboot4_cassandra.entities.User;
import com.java25.java25_springboot4_cassandra.repositories.UserRepository;
import reactor.core.publisher.Mono;

@Service
public class AuthService {

	private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepository;
	private final ModelMapper modelMapper;
	
	
    @Autowired
    public AuthService(
    		PasswordEncoder passwordEncoder,
    		UserRepository userRepository,
    		ModelMapper modelMapper) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;         
    }	
        	
    public Mono<User> registerUser(RegisterDto registerDto) {

    	String encodedPassword = passwordEncoder.encode(registerDto.getPassword());
        registerDto.setPassword(encodedPassword);
        
        User user = new User();        
        modelMapper.map(registerDto, user);
                	
        user.setId(UUID.randomUUID());
        user.setRoleIds(Set.of("e886a4b7-43fe-44e5-a973-95b152daa380"));  // ROLE_USER                  
        // user.setRoleIds(Set.of("fdd7e02a-38c7-45bc-8749-1780f2ab6333"));  // ROLE_ADMIN                  
        user.setFirstname(registerDto.getFirstname());
        user.setLastname(registerDto.getLastname());
        user.setEmail(registerDto.getEmail());
        user.setMobile(registerDto.getMobile());
        user.setUsername(registerDto.getUsername());
        user.setPassword(registerDto.getPassword());   
        user.setIsactivated(1);
        user.setIsblocked(0);
        user.setMailtoken(0);
        user.setUserpic("pix.png");
        user.setSecret("");
        user.setQrcodeurl("");

        return userRepository.save(user);
    
    }        
    
    public Mono<Boolean> getUserEmail(String emailadd) {
    	return userRepository.existsByEmail(emailadd);
    }
        
    public Mono<Boolean> getUserInfo(String username) {
    	return userRepository.existsByUsername(username);
    	
    }        
}