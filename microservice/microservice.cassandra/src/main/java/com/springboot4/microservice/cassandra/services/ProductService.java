// services/ProductService.java
package com.springboot4.microservice.cassandra.services;

import org.springframework.data.cassandra.core.query.Query;
import com.springboot4.microservice.cassandra.dto.AddproductDto;
import com.springboot4.microservice.cassandra.dto.ProductDto;
import com.springboot4.microservice.cassandra.entities.Product;
import com.springboot4.microservice.cassandra.repositories.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.cassandra.core.ReactiveCassandraOperations;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Service
public class ProductService {

    private final ReactiveCassandraOperations cassandraTemplate;
    private final ProductRepository productRepository;
    private final JmsClientService jmsClientService;
    private final ModelMapper modelMapper;

    public ProductService(
            ReactiveCassandraOperations cassandraTemplate,
            ProductRepository productRepository,
            JmsClientService jmsClientService,
            ModelMapper modelMapper) {
        this.cassandraTemplate = cassandraTemplate;
        this.productRepository = productRepository;
        this.jmsClientService = jmsClientService;
        this.modelMapper = modelMapper;
    }

    public Mono<Boolean> findDescription(String description) {
        return productRepository.existsByDescriptions(description);
    }


    public Mono<Product> saveAndNotify(AddproductDto dto) {
        Product product = modelMapper.map(dto, Product.class);
        product.setId(UUID.randomUUID());
        product.setCategory_id(2);
        product.setDescriptions(dto.getDescriptions());
        product.setQty(dto.getQty());
        product.setUnit(dto.getUnit());
        product.setCostprice(dto.getCostprice());
        product.setSellprice(dto.getSellprice());
        product.setSaleprice(dto.getSaleprice());
        product.setProductpicture(null);
        product.setAlertstocks(dto.getAlertstocks());
        product.setCriticalstocks(dto.getCriticalstocks());
    
        return productRepository.save(product)
                .flatMap(savedProduct -> 
                    publishAddEvent(savedProduct.getDescriptions())
                        .thenReturn(savedProduct)
                        
                );
    }    


    private Mono<Void> publishAddEvent(String description) {
        // Offload blocking JMS call to boundedElastic scheduler
        return Mono.fromRunnable(() -> 
                jmsClientService.sendMessage("new-product-events", description + " has been added")
        ).subscribeOn(Schedulers.boundedElastic()).then();
    }

    public Mono<Product> getProductId(UUID id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new BadCredentialsException("Product not found with ID: " + id)));
    }

    //create sasi index in cassandra
    public Flux<ProductDto> productSearch(String keyword, int page, int perPage) {
        int offset = page * perPage;
        return productRepository.searchProduct(keyword)
                .skip(offset)
                .take(perPage)
                .map(product -> modelMapper.map(product, ProductDto.class))
                .doOnNext(product -> publishJmsEvent("product-search-events", keyword + " searched."));
    }


    public Flux<Product> productList(int perpage, int offset) {
        Query query = Query.empty().limit(offset + perpage);
        return cassandraTemplate.select(query, Product.class)
                .skip(offset)
                .doOnNext(product -> publishJmsEvent("product-list-events",  " product list."));
    }

    public Mono<Long> totalProductRecords() {
        return productRepository.count();
    }

    public Mono<Long> countProductsByKeyword(String keyword) {
        return productRepository.countByDescriptionsLike(keyword);
    }

    /**
     * Helper method to dispatch blocking JMS tasks to a bounded elastic scheduler 
     * so it won't stall the WebFlux event loop threads.
     */
    private void publishJmsEvent(String destination, String message) {
        Mono.fromRunnable(() -> jmsClientService.sendMessage(destination, message))
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe();
    }
}