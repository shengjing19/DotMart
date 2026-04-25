package com.echo.dotmart.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类 (WebMvcConfigurer)
 * 配置静态资源处理 (Resource Handlers)。
 * 建立"虚拟路径"映射。
 * 由于 Spring Boot 打包运行后无法直接访问外部磁盘文件，
 * 此配置将 URL 路径 "/img/review/**" 映射到本地物理路径 "D:/dotmart_uploads/review/"，
 * 从而实现浏览器直接访问服务器本地存储的上传图片。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // 定义图片上传的物理路径
    // Windows
    //public static final String UPLOAD_FOLDER = "file:D:/dotmart_uploads/";

    // Mac
    //public static final String UPLOAD_FOLDER = "file:/Users/shengjing/dotmart_uploads/";

    // Linux
    public static final String UPLOAD_FOLDER = "file:/dotmart_uploads/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将 URL 前缀 /uploads/** 映射到整个 dotmart_uploads 根文件夹
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(UPLOAD_FOLDER);
    }
}