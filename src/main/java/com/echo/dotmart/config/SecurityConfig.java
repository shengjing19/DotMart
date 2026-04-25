package com.echo.dotmart.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 关闭 CSRF (前后端分离)
                .csrf(csrf -> csrf.disable())

                // 配置请求拦截规则
                .authorizeHttpRequests(auth -> auth
                        // 允许所有 /api/** 的请求访问 (包括登录、注册、获取分类)
                        .requestMatchers("/api/**").permitAll()
                        // 其他所有请求也放行 (开发阶段方便调试，生产环境再改)
                        .anyRequest().permitAll()
                );

        return http.build();
    }

    // 注册密码加密器 Bean (后续在 UserService 里加密密码时会用)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}