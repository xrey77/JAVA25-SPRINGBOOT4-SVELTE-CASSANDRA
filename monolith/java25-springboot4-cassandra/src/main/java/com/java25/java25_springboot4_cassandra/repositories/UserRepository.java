package com.java25.java25_springboot4_cassandra.repositories;

import java.util.UUID;

import org.springframework.data.cassandra.repository.AllowFiltering;
//import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;
import org.springframework.stereotype.Repository;
import com.java25.java25_springboot4_cassandra.entities.User;

@Repository
public interface UserRepository extends ReactiveCrudRepository<User, UUID> {	
    
	@AllowFiltering
	Mono<User> findByUsername(String username);
    
    @AllowFiltering
    Mono<Boolean> existsByEmail(String email);
    
    @AllowFiltering
    Mono<Boolean> existsByUsername(String username);

}


