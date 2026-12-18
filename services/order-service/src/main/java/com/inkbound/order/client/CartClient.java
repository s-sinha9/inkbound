package com.inkbound.order.client;

import com.inkbound.order.client.dto.CartResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class CartClient {

    public final RestClient restClient;

    public CartClient(@Qualifier("cartRestClient") RestClient restClient){
        this.restClient = restClient;
    }

    public CartResponse getCart(UUID customerId) {
        return restClient.get()
                .uri("/cart")
                .header("X-Customer-Id", customerId.toString())
                .retrieve()
                .body(CartResponse.class);
    }

}
