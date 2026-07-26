package com.java25.java25_springboot4_cassandra.repositories;


import java.util.UUID;

import org.springframework.data.cassandra.repository.AllowFiltering;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import com.java25.java25_springboot4_cassandra.entities.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ProductRepository extends ReactiveCassandraRepository<Product, UUID> {

    @AllowFiltering
    Mono<Product> findByDescriptions(String descriptions); 
        
    @AllowFiltering
    @Query("SELECT count(*) FROM products WHERE descriptions LIKE ?0")
    Mono<Long> countByDescriptionsLike(String keyword);
    
    @AllowFiltering
    @Query("SELECT * FROM products WHERE descriptions LIKE ?0")
    Flux<Product> searchProduct(String keyword);
    
    @AllowFiltering
    @Query("SELECT COUNT(*) FROM products WHERE descriptions LIKE ?0")    
    Mono<Long> countByDescriptionsRegexIgnoreCase(String keyword);
    
    @Query("SELECT * FROM products ORDER BY productpicture")
    Flux<Product> findProducts(Pageable pageable);            
    	
    @AllowFiltering
    Mono<Boolean> existsByDescriptions(String descriptions);
}
