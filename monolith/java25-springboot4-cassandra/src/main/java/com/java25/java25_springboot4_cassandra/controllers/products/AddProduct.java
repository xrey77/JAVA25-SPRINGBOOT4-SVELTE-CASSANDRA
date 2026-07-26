package com.java25.java25_springboot4_cassandra.controllers.products;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.java25.java25_springboot4_cassandra.dto.AddproductDto;
import com.java25.java25_springboot4_cassandra.services.ProductService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/take")
public class AddProduct {

	
	private final ProductService productService;
	private final JmsClientService jmsClientService;

	public AddProduct(ProductService productService, JmsClientService jmsClientService) {
		this.productService = productService;
		this.jmsClientService = jmsClientService;
	}
	
	@PostMapping("/addproduct")
	public Mono<ResponseEntity<Map<String, String>>> addProduct(@RequestBody AddproductDto product) {
    	return productService.findDescription(product.getDescriptions())
    		    .flatMap(descriptionExist -> {
    		        if (descriptionExist) {
    		        	
    		            return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT)
    		                .body(Map.of(
    		                    "message", "Description is already exists."
    		                )));
    		            
    		        } else {
    		        	
    		        	return productService.addToProduct(product)
							.then(Mono.fromRunnable(() -> 
								jmsClientService.sendMessage("new-product-events", product.getDescriptions() + " has been added")
							))
    		        	    .thenReturn(ResponseEntity.status(HttpStatus.CREATED)
    		        	    .body(Map.of("message", "New Product is successfully added.")));
    		        }    		        		        	
    		        	
    		    });		
		
	}
	
}
