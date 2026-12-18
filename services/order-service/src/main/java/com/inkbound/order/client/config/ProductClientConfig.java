package com.inkbound.order.client.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class ProductClientConfig {

    @Bean
    public RestClient productRestClient(RestClient.Builder builder,
                                        @Value("${product-service.base-url}") String baseurl){
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));

        return builder.baseUrl(baseurl).requestFactory(requestFactory).build();
    }
}
