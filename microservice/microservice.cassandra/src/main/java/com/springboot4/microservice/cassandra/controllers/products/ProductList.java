// controllers/ProductList.java
package com.springboot4.microservice.cassandra.controllers.products;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot4.microservice.cassandra.entities.Product;
import com.springboot4.microservice.cassandra.services.ProductService;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/take")
public class ProductList {

    private final ProductService productService;

    public ProductList(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping(path="/products/list/{page}")
    public Mono<ResponseEntity<Map<String, Object>>> productList(@PathVariable Integer page) {
        int perpage = 5;
        int offset = (page - 1) * perpage;

        return Mono.zip(
            productService.totalProductRecords(),
            productService.productList(perpage, offset).collectList()
        ).map(tuple -> {
            long totalRecords = tuple.getT1();
            List<Product> products = tuple.getT2();

            if (products.isEmpty()) {
                Map<String, Object> errorResponse = Map.of("message", "No record(s) found.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }

            int totalPage = (int) Math.ceil((double) totalRecords / perpage);

            Map<String, Object> response = new HashMap<>();
            response.put("page", page);
            response.put("totpage", totalPage);
            response.put("totalrecords", totalRecords);
            response.put("products", products);
            return ResponseEntity.ok(response);
        });
    }
}
