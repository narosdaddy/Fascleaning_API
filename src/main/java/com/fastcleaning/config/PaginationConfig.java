package com.fastcleaning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;

@Configuration
public class PaginationConfig {

    @Bean
    public PageableHandlerMethodArgumentResolverCustomizer paginationCustomizer() {
        return pageableResolver -> {
            pageableResolver.setMaxPageSize(100); // Taille maximale de page
        };
    }

    @Bean
    public PageRequest defaultPageRequest() {
        return PageRequest.of(0, 20); // Page 0, 20 éléments par page
    }
} 