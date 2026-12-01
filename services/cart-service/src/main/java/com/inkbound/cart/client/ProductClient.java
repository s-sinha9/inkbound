package com.inkbound.cart.client;

import com.inkbound.cart.client.dto.ProductServiceResponse;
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

    public ProductServiceResponse getProduct(UUID id){
        return restClient.get().uri("/products/{id}",id).retrieve().body(ProductServiceResponse.class);

    }
}
