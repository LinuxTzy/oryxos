package io.oryxos.web.auth;

import io.oryxos.web.error.InvalidTokenException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 每请求一次的 JWT 过滤器：{@code Authorization: Bearer <token>} 有效则把用户名注入 SecurityContext； 无头或 token
 * 坏一律按匿名放行——是否拒绝由 SecurityConfig 的授权规则 + JsonAuthenticationEntryPoint 决定。
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

  private static final String PREFIX = "Bearer ";

  private final JwtTokenService tokenService;

  public JwtAuthFilter(JwtTokenService tokenService) {
    this.tokenService = tokenService;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String header = request.getHeader("Authorization");
    if (header != null && header.startsWith(PREFIX)) {
      try {
        String username = tokenService.parse(header.substring(PREFIX.length()));
        UsernamePasswordAuthenticationToken auth =
            new UsernamePasswordAuthenticationToken(username, null, List.of());
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);
      } catch (InvalidTokenException e) {
        // 坏 token 按匿名继续——受保护端点会由入口点统一 401，不在这里提前中断
        SecurityContextHolder.clearContext();
      }
    }
    filterChain.doFilter(request, response);
  }
}
