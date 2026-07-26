// controllers/GetUserId.java
package com.springboot4.microservice.cassandra.controllers.users;

import com.springboot4.microservice.cassandra.dto.UserResponseDto;
import com.springboot4.microservice.cassandra.services.UserService;
// import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

// import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/getuserid/{id}")
    public Mono<ResponseEntity<UserResponseDto>> getUserById(@PathVariable UUID id) {
        return userService.getUserById(id)
            .map(ResponseEntity::ok)
            .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }
}


// package com.springboot4.microservice.cassandra.controllers.users;

// import java.util.LinkedHashMap;
// import java.util.Map;
// import java.util.UUID;

// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
// import com.springboot4.microservice.cassandra.services.UserService;
// import com.springboot4.microservice.cassandra.services.JmsClientService;
// import reactor.core.publisher.Mono;

// @RestController
// @RequestMapping("/api")
// public class GetUserId {

// 	private final UserService userService;
// 	private final JmsClientService jmsClientService;
		
// 	public GetUserId(UserService userService, JmsClientService jmsClientService) {
// 		this.userService = userService;		
// 		this.jmsClientService = jmsClientService;		
// 	}
	
// 	@GetMapping(path="/getuserid/{id}")
// 	public Mono<ResponseEntity<Object>> getUserById(@PathVariable UUID id) {
// 	    return userService.getUserById(id)

// 	        .map(user -> {
// 				jmsClientService.sendMessage("getuserid-events", user.getUsername() + " retrieved userid.");

// 	            Map<String, Object> map = new LinkedHashMap<>();
// 	            map.put("id", id);
// 	            map.put("firstname", user.getFirstname());
// 	            map.put("lastname", user.getLastname());
// 	            map.put("email", user.getEmail());
// 	            map.put("mobile", user.getMobile());
// 	            map.put("username", user.getUsername());
// 	            map.put("userpic", user.getUserpic());
//                 if ("".equals(user.getQrcodeurl())) {
//     	            map.put("qrcodeurl", null);                	                	
//                 } else {
//     	            map.put("qrcodeurl", user.getQrcodeurl());                	
//                 }	            
// 	            map.put("isactivated", user.getIsactivated()); 
// 	            map.put("isblocked", user.getIsblocked());
// 	            map.put("mailtoken", user.getMailtoken());	            
// 	            map.put("message", "Your Details has successfully retrieved.");	            
// 	            return ResponseEntity.ok((Object) map);
// 	        })
// 	        .switchIfEmpty(Mono.defer(() -> {
// 	            // Reactive equivalent of catching a "Not Found" situation
// 	            Map<String, Object> errorMap = new LinkedHashMap<>();
// 	            errorMap.put("message", "User not found with ID: " + id);
// 	            return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorMap));
// 	        }))
// 	        .onErrorResume(error -> {
// 	            // Reactive equivalent of a catch block for Database/Cassandra/System errors
// 	            Map<String, Object> errorMap = new LinkedHashMap<>();
// 	            errorMap.put("message", "An error occurred while retrieving user details.");
// 	            errorMap.put("error", error.getMessage());
// 	            return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMap));
// 	        });
// 	}
// }
