package com.inventory.system.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/sale/images/**")
                .addResourceLocations("file:E:/3/java02/BIG/uploads/sale-images/");

        registry.addResourceHandler("/item/images/**")
                .addResourceLocations("file:E:/3/java02/BIG/uploads/item-images/");
    }
}

