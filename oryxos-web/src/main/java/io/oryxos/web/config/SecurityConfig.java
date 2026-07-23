package io.oryxos.web.config;

import io.oryxos.web.auth.JsonAuthenticationEntryPoint;
import io.oryxos.web.auth.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 管理台 API 安全链（32 节登录功能）：无会话无状态，/api/v1/auth/login 与静态/Swagger/健康检查放行， 其余一律需 JWT。注意 /admin/**
 * 必须放行——登录页本身就在这个 SPA 里。后期 SSO 的 /auth/sso/* 端点在此追加放行。 （{@code AuthProperties} 已由 {@code
 * AuthConfig} 注册，此处不重复 {@code @EnableConfigurationProperties}。）
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  SecurityFilterChain apiSecurity(
      HttpSecurity http, JwtAuthFilter jwtAuthFilter, JsonAuthenticationEntryPoint entryPoint)
      throws Exception {
    http.csrf(csrf -> csrf.disable()) // 无状态 Bearer API，无 Cookie 会话，CSRF 不适用
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth ->
                auth
                    // 登录端点（后期 SSO 的 authorize/callback 在此追加）
                    .requestMatchers("/api/v1/auth/login")
                    .permitAll()
                    // Swagger 文档
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                    .permitAll()
                    // 管理台 SPA 静态资源（登录页就在其中，必须放行）
                    .requestMatchers("/admin", "/admin/**")
                    .permitAll()
                    // 健康检查
                    .requestMatchers("/actuator/health", "/actuator/health/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .exceptionHandling(eh -> eh.authenticationEntryPoint(entryPoint))
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }
}
