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
import org.springframework.security.authentication.BadCredentialsException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
public class LoginController {

	private final UserService userService;	
	private final JwtService jwtService;	
	private final PasswordEncoder passwordEncoder;
	private final RoleRepository roleRepository;
	
	public LoginController(
			RoleRepository roleRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			UserService userService) {
		this.roleRepository = roleRepository;
		this.userService = userService;
		this.jwtService = jwtService;
		this.passwordEncoder = passwordEncoder;
	}

	@PostMapping(path="/signin")
	public Mono<ResponseEntity<Map<String, Object>>> signIn(@RequestBody LoginDto loginDto) {
		return userService.getUserinfo(loginDto.getUsername())
			// Trigger an error if the user sequence is empty (User not found)
			.switchIfEmpty(Mono.error(new BadCredentialsException("Invalid username or password")))
			.flatMap(user -> {
				if (passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
					return roleRepository.findAllById(user.getRoleIds())
						.map(Role::getName)
						.collectList()
						.map(names -> String.join(", ", names))
						.map(rolename -> {
							String token = jwtService.generateToken2(user);
							Map<String, Object> map = new HashMap<>();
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

							map.put("token", token);
							map.put("roles", rolename);
							map.put("message", "You have logged-in successfully");							
							return ResponseEntity.ok(map);
						});
				} else {
					// Trigger an error if passwords do not match
					return Mono.error(new BadCredentialsException("Invalid password."));
				}
			});
	}
}


// package com.java25.java25_springboot4_cassandra.controllers.userAccess;

// import java.util.HashMap;
// import java.util.Map;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
// import com.java25.java25_springboot4_cassandra.dto.LoginDto;
// import com.java25.java25_springboot4_cassandra.entities.Role;
// import com.java25.java25_springboot4_cassandra.repositories.RoleRepository;
// import com.java25.java25_springboot4_cassandra.services.JwtService;
// import com.java25.java25_springboot4_cassandra.services.UserService;
// import reactor.core.publisher.Mono;

// @RestController
// @RequestMapping("/auth")
// public class LoginController {

// 	private final UserService userService;	
// 	private final JwtService jwtService;	
// 	private final PasswordEncoder passwordEncoder;
// 	private final RoleRepository roleRepository;
	
// 	public LoginController(
// 			RoleRepository roleRepository,
// 			PasswordEncoder passwordEncoder,
// 			JwtService jwtService,
// 			UserService userService) {
// 		this.roleRepository = roleRepository;
// 		this.userService = userService;
// 		this.jwtService = jwtService;
// 		this.passwordEncoder = passwordEncoder;
// 	}

	
// 	@PostMapping(path="/signin")
// 	public Mono<ResponseEntity<Map<String, Object>>> signIn(@RequestBody LoginDto loginDto) {
// 		return userService.getUserinfo(loginDto.getUsername())
// 			.flatMap(user -> {
// 				if (passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
// 					return roleRepository.findAllById(user.getRoleIds())
// 						.map(Role::getName)
// 						.collectList()
// 						.map(names -> String.join(", ", names))
// 						.map(rolename -> {
// 							String token = jwtService.generateToken2(user);
// 							Map<String, Object> map = new HashMap<>();
// 							map.put("message", "You have logged-in successfully");
// 							map.put("id", user.getId().toString());
// 							map.put("firstname", user.getFirstname());
// 							map.put("lastname", user.getLastname());
// 							map.put("email", user.getEmail());
// 							map.put("mobile", user.getMobile());
// 							map.put("username", user.getUsername());
// 							map.put("userpic", user.getUserpic());							
// 							map.put("isactivated", user.getIsactivated()); 
// 							map.put("isblocked", user.getIsblocked());
							
// 							if ("".equals(user.getQrcodeurl())) {
// 								map.put("qrcodeurl", null);	                        	
// 							} else {
// 								map.put("qrcodeurl", user.getQrcodeurl());	                        	
// 							}
// 							map.put("roles", rolename);
// 							map.put("token", token);
// 							return ResponseEntity.ok(map);
// 						});
// 				} else {
// 					return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
// 				}
// 			});
// 	}
// }
