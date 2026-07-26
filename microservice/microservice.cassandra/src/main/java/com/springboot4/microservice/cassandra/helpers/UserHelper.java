// package com.springboot4.microservice.cassandra.helpers;

// import org.springframework.stereotype.Component;
// import org.springframework.util.StringUtils;
// import com.springboot4.microservice.cassandra.repositories.UserRepository;
// import reactor.core.publisher.Mono;

// @Component
// public class UserHelper {

//     private final UserRepository userRepository;

//     public UserHelper(UserRepository userRepository) {
//         this.userRepository = userRepository;
//     }

//     public Mono<Boolean> getUserInfo(String username) {
//         if (!StringUtils.hasText(username)) {
//             return Mono.just(Boolean.FALSE);
//         }
//         return userRepository.existsByUsername(username);
//     }    

// }
// // public Mono<Boolean> getUserInfo(String username) {
// //     if (username == null || username.isBlank()) {
// //         return Mono.just(false);
// //     }
// //     return userRepository.existsByUsername(username);
// // }
