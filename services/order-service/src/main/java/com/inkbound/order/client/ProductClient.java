package com.inkbound.order.client;

import com.inkbound.order.client.dto.ProductResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class ProductClient {
    private final RestClient restClient;

    public ProductClient(@Qualifier("productRestClient") RestClient restClient){
        this.restClient = restClient;
    }

    public ProductResponse getProductById(UUID productId){
        return restClient.get().uri("/products/{id}",productId).retrieve().body(ProductResponse.class);
    }
}
