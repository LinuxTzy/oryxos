package io.oryxos.web.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

/** JWT 过滤器：有效 Bearer 注入认证；无头/坏 token 按匿名放行（不抛、不拦，由入口点拒）。 */
class JwtAuthFilterTest {

  private static final String SECRET = "test-secret-key-0123456789abcdef0123456789";

  private final JwtTokenService tokens = new JwtTokenService(new AuthProperties(SECRET, 3600));
  private final JwtAuthFilter filter = new JwtAuthFilter(tokens);

  @AfterEach
  void clearContext() {
    SecurityContextHolder.clearContext();
  }

  private static FilterChain noopChain() {
    return (req, res) -> {};
  }

  @Test
  @DisplayName("有效 Bearer token → SecurityContext 注入用户名")
  void validTokenAuthenticates() throws ServletException, IOException {
    MockHttpServletRequest req = new MockHttpServletRequest();
    req.addHeader("Authorization", "Bearer " + tokens.issue("admin"));

    filter.doFilter(req, new MockHttpServletResponse(), noopChain());

    assertEquals("admin", SecurityContextHolder.getContext().getAuthentication().getName());
  }

  @Test
  @DisplayName("无 Authorization 头 → 匿名放行")
  void noHeaderStaysAnonymous() throws ServletException, IOException {
    filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), noopChain());

    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  @Test
  @DisplayName("坏 token → 匿名放行不抛异常")
  void badTokenStaysAnonymous() throws ServletException, IOException {
    MockHttpServletRequest req = new MockHttpServletRequest();
    req.addHeader("Authorization", "Bearer not.a.token");

    filter.doFilter(req, new MockHttpServletResponse(), noopChain());

    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }
}
