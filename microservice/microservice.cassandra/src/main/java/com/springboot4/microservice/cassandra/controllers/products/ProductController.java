// controllers/prooducts/AddProduct.java
package com.springboot4.microservice.cassandra.controllers.products;

import com.springboot4.microservice.cassandra.dto.AddproductDto;
// import com.springboot4.microservice.cassandra.entities.Product;
import com.springboot4.microservice.cassandra.services.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/addproduct")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ResponseEntity<Map<String, String>>> addProduct(@RequestBody AddproductDto productDto) {
        return productService.findDescription(productDto.getDescriptions())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.just(ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(Map.of("message", "Description already exists.")));
                    }

                    return productService.saveAndNotify(productDto)
                            .thenReturn(ResponseEntity
                                    .status(HttpStatus.CREATED)
                                    .body(Map.of("message", "New Product successfully added.")));
                });
    }
}