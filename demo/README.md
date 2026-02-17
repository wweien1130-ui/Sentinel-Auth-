# 项目介绍
### Sa-Token

通过引入的Sa-Token框架，实现了用户登录认证、权限管理、会话跟踪等功能。
````shell
<!-- Sa-Token 权限认证 -->
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-spring-boot-starter</artifactId>
            <version>1.34.0</version>
        </dependency>



        <!-- Sa-Token Redis支持 -->
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-dao-redis</artifactId>
            <version>1.34.0</version>
        </dependency>
````

eg:       
```shell
StpUtil.login(admin.getId());
```

通过传入用户id，Sa-token会自动创建登录会话和token令牌，且将用户信息存储到会话中。
![img.png](img.png)
其中：

    session中会创建以satoken:login:session:9为键，对应的用户信息为值的hash

    token中会创建以satoken:login:token:65e29219-abdd-4f27-b17d-da0c1cefe508为键，对应的用户id为值的hash

    在application.yml中规定对应键的过期时间等等





### 1. CorsConfig.java - 全局跨域配置
```shell
@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        // 全局配置，对所有接口生效
        config.addAllowedOriginPattern("*"); // 允许所有域名
        source.registerCorsConfiguration("/**", config); // 应用到所有路径
    }
}

```
作用：

✅ 全局跨域处理：配置一次，所有接口都支持跨域
✅ 无需再写@CrossOrigin：Controller中不需要单独添加跨域注解
✅ 前后端联调必需：解决浏览器同源策略限制


### 2. SaTokenConfigure.java - 权限拦截配置
```shell
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            StpUtil.checkLogin(); // 检查登录状态
        }))
        .addPathPatterns("/admin/**") // 保护admin接口
        .excludePathPatterns("/login/**", "/common/**"); // 排除公开接口
    }
}

```
作用：

✅ 安全防护：防止未登录用户访问敏感接口
✅ 数据保护：避免数据泄露风险
✅ 权限控制：只有携带有效token的用户才能访问
