package com.diary.config;

import com.diary.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private LoginInterceptor loginInterceptor;

    // 本地文件存储路径
    @Value("${upload.path:C:/Users/鸡尾酒/Desktop/新建文件夹 (2)/Education/diary-backed/profile_photo/}")
    private String uploadPath;

    // 背景图片存储路径
    private String backgroundPath = "C:/Users/鸡尾酒/Desktop/新建文件夹 (2)/Education/diary-backed/bc/";

    // 跨域配置
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*") // 允许所有前端地址
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    // 静态资源映射配置
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射 profile_photo 目录
        registry.addResourceHandler("/profile_photo/**")
                .addResourceLocations("file:" + uploadPath);
        
        // 映射 bc 目录（背景图片）
        registry.addResourceHandler("/bc/**")
                .addResourceLocations("file:" + backgroundPath);
    }

    // 拦截器配置
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/user/register", // 放行注册
                        "/user/login",    // 放行登录
                        "/upload",        // 放行上传
                        "/profile_photo/**", // 放行静态资源
                        "/bc/**" // 放行背景图片
                );
    }
}