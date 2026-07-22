package com.java25.java25_springboot4_cassandra.controllers.products;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.java25.java25_springboot4_cassandra.entities.Product;
import com.java25.java25_springboot4_cassandra.services.ProductService;
import com.java25.java25_springboot4_cassandra.services.JmsClientService;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/take")
public class ProductList {

    private final ProductService productService;
	private final JmsClientService jmsClientService;

    public ProductList(ProductService productService, JmsClientService jmsClientService) {
        this.productService = productService;
		this.jmsClientService = jmsClientService;        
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
            jmsClientService.sendMessage("product-list-events", " product list");

            return ResponseEntity.ok(response);
        });
    }
}
