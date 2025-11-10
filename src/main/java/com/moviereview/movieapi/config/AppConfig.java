package com.moviereview.movieapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AppConfig {

    @Value("${tmdb.api.baseurl}") // properties의 값을 주입
    private String tmdbBaseUrl;

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder
                .baseUrl(tmdbBaseUrl) // 기본 URL 설정
                .build();
    }
}