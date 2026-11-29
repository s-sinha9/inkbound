package com.inkbound.product.controller;

import com.inkbound.product.dto.CreateProductRequest;
import com.inkbound.product.dto.ProductResponse;
import com.inkbound.product.model.Category;
import com.inkbound.product.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    public ProductController(ProductService productService){
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest product){
        log.info("Received request to create product: name={}", product.getName());
        ProductResponse response=productService.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(@PageableDefault(size=20) Pageable pageable){
        log.info("ProductController.getAllProducts");
        Page<ProductResponse> res = productService.getAllProducts(pageable);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable UUID id) {
        log.info("Fetching product with id={}", id);
        ProductResponse res = productService.getProductById(id);
        return ResponseEntity.ok(res);

    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductResponse>> getProductByCategory(@PathVariable Category category){
        log.info("ProductController.getProductByCategory");
        List<ProductResponse> res = productService.getProductsByCategory(category);
        return ResponseEntity.ok(res);

    }

    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponse>> searchProducts(@RequestParam(name="keyword") String keyword, @PageableDefault(size=20) Pageable pageable){
        log.info("ProductController.searchProducts");
        Page<ProductResponse> res = productService.searchProducts(keyword,pageable);
        return ResponseEntity.ok(res);

    }

}