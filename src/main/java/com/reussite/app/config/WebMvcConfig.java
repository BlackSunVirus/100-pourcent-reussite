package com.reussite.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.reussite.app.service.ArticleFileStorageService;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final NotificationInterceptor notificationInterceptor;
    private final ArticleFileStorageService articleFileStorage;

    public WebMvcConfig(NotificationInterceptor notificationInterceptor, ArticleFileStorageService articleFileStorage) {
        this.notificationInterceptor = notificationInterceptor;
        this.articleFileStorage = articleFileStorage;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(notificationInterceptor)
                .addPathPatterns("/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(articleFileStorage.dossier().toUri().toString() + "/");
    }
}
