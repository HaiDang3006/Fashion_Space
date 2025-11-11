package org.example.Fashion_Store.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Cấu hình cho file tĩnh trong static/
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");

        // Cấu hình cho ảnh từ thư mục ngoài image/
        registry.addResourceHandler("/image/**")
                .addResourceLocations("file:image/");
    }
}