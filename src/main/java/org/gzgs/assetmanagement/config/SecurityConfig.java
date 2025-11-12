package org.gzgs.assetmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authz -> authz
                        .anyRequest().permitAll()  // 暂时允许所有请求通过
                )
                .csrf(AbstractHttpConfigurer::disable);     // 禁用 CSRF 保护
        // 需要认证的方案
//        http
//                .authorizeHttpRequests(authz -> authz
//                        .requestMatchers("/login").permitAll()  // 允许所有人访问登录页面
//                        .anyRequest().authenticated()           // 其他所有请求都需要认认证
//                .csrf(AbstractHttpConfigurer::disable);     // 禁用 CSRF 保护

        return http.build();
    }
}
