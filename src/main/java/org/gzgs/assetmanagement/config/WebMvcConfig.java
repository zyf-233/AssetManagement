package org.gzgs.assetmanagement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;
    private final RoleCheckInterceptor roleCheckInterceptor;

    public WebMvcConfig(JwtInterceptor jwtInterceptor, RoleCheckInterceptor roleCheckInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
        this.roleCheckInterceptor = roleCheckInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册JWT拦截器，拦截所有请求，但排除特定的公共接口
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**");
        
        // 注册角色权限检查拦截器，确保在JWT拦截器之后执行
        registry.addInterceptor(roleCheckInterceptor)
                .addPathPatterns("/**")
                .order(1); // 设置拦截器顺序，确保在jwtInterceptor之后执行
    }
}