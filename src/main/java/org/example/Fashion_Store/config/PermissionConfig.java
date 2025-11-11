package org.example.Fashion_Store.config;

import org.example.Fashion_Store.components.PermissionComponents;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class PermissionConfig implements WebMvcConfigurer {

    @Autowired
    PermissionComponents permissionComponents;


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(permissionComponents)
//        .addPathPatterns("/admin/*") // thực thi tất cả đường dẫn
//                .excludePathPatterns("/admin/login"); //KHông thuwjcc thi những qua handlerInterceptor
        registry.addInterceptor(permissionComponents).addPathPatterns("/**").excludePathPatterns("/login");
    }
}
