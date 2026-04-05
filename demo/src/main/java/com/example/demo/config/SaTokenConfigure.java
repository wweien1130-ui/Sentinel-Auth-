package com.example.demo.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.interceptor.AnnotationPermissionInterceptor;
import com.example.demo.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    @Autowired
    private AnnotationPermissionInterceptor annotationPermissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册Sa-Token基础拦截器，验证登录状态
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // 检查用户是否已登录
                    StpUtil.checkLogin();
                }))
                .addPathPatterns("/**") // 拦截所有请求
                .excludePathPatterns("/login", "/logout", "/captcha", "/myAPI/login", "/myAPI/logout", "/myAPI/captcha", "/common/**", "/upload/**",
                        "/doc.html", "/v3/api-docs", "/swagger-ui/**", "/webjars/**"); // 排除公共接口

        // 注册权限验证拦截器 - 仅对需要权限验证的路径进行拦截
        // 对于目前存在的问题，我们暂时仅对 /admin/** 和 /api/** 路径进行权限验证
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/admin/**", "/api/**") // 限制权限验证范围，避免影响普通API调用
                .excludePathPatterns("/login", "/logout", "/captcha", "/myAPI/login", "/myAPI/logout", "/myAPI/captcha", "/common/**", "/upload/**",
                        "/doc.html", "/v3/api-docs", "/swagger-ui/**", "/webjars/**");

        // 注册注解权限验证拦截器 - 仅对带注解的方法进行验证
        registry.addInterceptor(annotationPermissionInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/logout", "/captcha", "/myAPI/login", "/myAPI/logout", "/myAPI/captcha", "/common/**", "/upload/**",
                        "/doc.html", "/v3/api-docs", "/swagger-ui/**", "/webjars/**");
    }


    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 配置跨域
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }


}