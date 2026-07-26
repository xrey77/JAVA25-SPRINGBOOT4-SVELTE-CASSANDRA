package com.java25.java25_springboot4_cassandra.services;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import com.java25.java25_springboot4_cassandra.dto.AddproductDto;
import com.java25.java25_springboot4_cassandra.dto.ProductDto;
import com.java25.java25_springboot4_cassandra.entities.Product;
import com.java25.java25_springboot4_cassandra.repositories.ProductRepository;
import org.springframework.data.cassandra.core.ReactiveCassandraOperations;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.data.cassandra.core.query.Query;
import java.util.UUID;

@Service
public class ProductService {

    private final ReactiveCassandraOperations cassandraTemplate;
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public ProductService(
    		ReactiveCassandraOperations cassandraTemplate,
    		ModelMapper modelMapper, 
    		ProductRepository productRepository) {
    	this.cassandraTemplate = cassandraTemplate;
        this.modelMapper = modelMapper;
        this.productRepository = productRepository;
    }

    public Mono<Long> totalProductRecords() {
        return productRepository.count();
    }

    public Mono<Long> countProductsByKeyword(String keyword) {
        return productRepository.countByDescriptionsLike(keyword);
    }

    public Flux<ProductDto> productSearch(String keyword, int page, int perPage) {
        int offset = page * perPage;
        return productRepository.searchProduct(keyword)
                .skip(offset)
                .take(perPage)
                .map(product -> modelMapper.map(product, ProductDto.class));
    }
                
    public Flux<Product> productList(int perpage, int offset) {
        Query query = Query.empty().limit(offset + perpage);
        return cassandraTemplate.select(query, Product.class)
                .skip(offset); // Skips the first N items to simulate offset
    }
    
    public Mono<Product> getProductId(UUID id) {
   	 	return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Product not found with id: " + id)));    	
   }
        
    public Mono<Product> getProductinfo(String descriptions) {
      	return productRepository.findByDescriptions(descriptions)
                .switchIfEmpty(Mono.error(new RuntimeException("Product not found with description : " + descriptions)));    	
    }
    
    public Mono<Boolean> findDescription(String descriptions) {
        return productRepository.existsByDescriptions(descriptions);
    }    
    
    public Mono<Product> addToProduct(AddproductDto productDto) {
        Product product = new Product();        
        modelMapper.map(productDto, product);
                	
        product.setId(UUID.randomUUID());
        product.setCategory(productDto.getCategory());
        product.setDescriptions(productDto.getDescriptions());
        product.setQty(productDto.getQty());
        product.setUnit(productDto.getUnit());
        product.setCostprice(productDto.getCostprice());
        product.setSellprice(productDto.getSellprice());
        product.setSaleprice(productDto.getSaleprice());
        product.setProductpicture(productDto.getProductpicture());
        product.setAlertstocks(productDto.getAlertstocks());
        product.setCriticalstocks(productDto.getCriticalstocks());
        return productRepository.save(product);
    }        
}
