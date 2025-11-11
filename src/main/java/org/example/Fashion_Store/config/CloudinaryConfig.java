package org.example.Fashion_Store.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "dgg4ukgp9",
                "api_key", "933224238591735",
                "api_secret", "C0wXY-hxVzEW9bMrx_H8WWilYrE",
                "secure", true
        ));
    }
}
