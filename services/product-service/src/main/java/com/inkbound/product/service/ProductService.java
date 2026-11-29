package com.inkbound.product.service;


import com.inkbound.product.dto.CreateProductRequest;
import com.inkbound.product.dto.ProductResponse;
import com.inkbound.product.exception.ProductNotFoundException;
import com.inkbound.product.model.Category;
import com.inkbound.product.model.Product;
import com.inkbound.product.repository.ProductRepository;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
//    private final Map<UUID, Product> products = new ConcurrentHashMap<>();
    private final ProductRepository repository;

    public ProductService(ProductRepository productRepository){
        this.repository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request){
        log.info("Creating product: name={}, category={}",
                request.getName(), request.getCategory());
        Product product = Product.create(
                request.getName(),
                request.getPrice(),
                request.getCategory(),
                request.getDescription()
        );
        Product savedProduct = repository.save(product);
        return mapToResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable){
        log.info("ProductService.getAllProducts");
        Page<Product> products = repository.findAll(pageable);
        return products.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID id){
        log.info("ProductService.getProductById: "+id);
        Product product = repository.findById(id).orElseThrow(()->new ProductNotFoundException(id));
        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Category category){
        log.info("ProductService.getProductsByCategory "+category);
        List<Product> products = repository.findByCategory(category);
        return products.stream().map(this::mapToResponse).toList();

    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(
            String keyword,
            Pageable pageable
    ){
        log.info("ProductService.searchProducts");
        Page<Product> products =
                repository.findByNameContainingIgnoreCase(keyword, pageable);

        return products.map(this::mapToResponse);

    }


    private ProductResponse mapToResponse(Product product){
        ProductResponse pr = new ProductResponse();
        pr.setId(product.getId());
        pr.setName(product.getName());
        pr.setCategory(product.getCategory());
        pr.setPrice(product.getPrice());
        pr.setDescription(product.getDescription());
        return pr;
    }
}