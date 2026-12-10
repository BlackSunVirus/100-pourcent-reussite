package com.reussite.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient freeMobileRestClient() {
        return RestClient.builder()
                .baseUrl("https://smsapi.free-mobile.fr")
                .build();
    }
}
