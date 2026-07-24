package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    // 本地图片存放的文件夹，提前手动在电脑上创建这个文件夹
    private static final String IMAGE_SAVE_PATH = "D:/snack_images/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射规则：访问 /images/xxx.jpg 就去本地文件夹找对应文件
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + IMAGE_SAVE_PATH);
    }
}
