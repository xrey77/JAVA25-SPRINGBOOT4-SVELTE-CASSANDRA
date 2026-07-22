// controllers/LoginController.java
package com.java25.java25_springboot4_cassandra.controllers.userAccess;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.java25.java25_springboot4_cassandra.dto.LoginDto;
import com.java25.java25_springboot4_cassandra.entities.Role;
import com.java25.java25_springboot4_cassandra.repositories.RoleRepository;
import com.java25.java25_springboot4_cassandra.services.JwtService;
import com.java25.java25_springboot4_cassandra.services.UserService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;
import org.springframework.security.authentication.BadCredentialsException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/auth")
public class LoginController {

	private final UserService userService;	
	private final JwtService jwtService;	
	private final PasswordEncoder passwordEncoder;
	private final RoleRepository roleRepository;
	private final JmsClientService jmsClientService;

	public LoginController(
			RoleRepository roleRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			UserService userService,
			JmsClientService jmsClientService
		) { 
		this.roleRepository = roleRepository;
		this.userService = userService;
		this.jwtService = jwtService;
		this.passwordEncoder = passwordEncoder;
		this.jmsClientService = jmsClientService;		
	}

	@PostMapping(path="/signin")
	public Mono<ResponseEntity<Map<String, Object>>> signIn(@RequestBody LoginDto loginDto) {
		return userService.getUserinfo(loginDto.getUsername())
			.switchIfEmpty(Mono.error(new BadCredentialsException("Invalid username, please register.")))
			.flatMap(user -> {
				if (passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {

					return roleRepository.findAllById(user.getRoleIds())
						.map(Role::getName)
						.collectList()
						.flatMap(roles -> {
							String roleName = roles.getFirst();							
							String jwtToken = jwtService.generateToken2(user);
							Map<String, Object> response = new HashMap<>();
							response.put("token", jwtToken);
							response.put("username", user.getUsername());
							return Mono.fromCallable(() -> {
								jmsClientService.sendMessage("login-events", loginDto.getUsername() + " signed in.");
								return new HashMap<String, Object>();
							})
							.subscribeOn(Schedulers.boundedElastic())
							.map(map -> {
								map.put("id", user.getId());
								map.put("firstname", user.getFirstname());
								map.put("lastname", user.getLastname());
								map.put("email", user.getEmail());
								map.put("mobile", user.getMobile());
								map.put("username", user.getUsername());							
								map.put("userpic", user.getUserpic());							
								map.put("isactivated", user.getIsactivated()); 
								map.put("isblocked", user.getIsblocked());
								if ("".equals(user.getQrcodeurl())) {
									map.put("qrcodeurl", null);	                        	
								} else {
									map.put("qrcodeurl", user.getQrcodeurl());	                        	
								}
								map.put("token", jwtToken);
								map.put("roles", roleName);
								map.put("message", "You have logged-in successfully");							
								return ResponseEntity.ok(map);
							});							
						});
				} else {
					return Mono.error(new BadCredentialsException("Invalid password."));
				}
			});
	}
}