package com.springboot4.microservice.cassandra.repositories;

import java.util.UUID;

// import org.springframework.data.cassandra.repository.AllowFiltering;
//import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;
import org.springframework.stereotype.Repository;
import com.springboot4.microservice.cassandra.entities.User;

@Repository
public interface UserRepository extends ReactiveCrudRepository<User, UUID> {	
    
	// @AllowFiltering
	Mono<User> findByUsername(String username);

	Mono<User> findByEmail(String useremail);
    
    // @AllowFiltering
    Mono<Boolean> existsByEmail(String email);
    
    // @AllowFiltering
    Mono<Boolean> existsByUsername(String username);

}


