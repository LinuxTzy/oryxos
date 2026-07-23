package io.oryxos.boot;

import io.oryxos.web.auth.JwtTokenService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/**
 * 整机测试统一取"已认证"请求头：直接由 {@link JwtTokenService} 给 admin 签 JWT（等价于登录成功后的 Bearer）。 登录端点 {@code POST
 * /api/v1/auth/login}（AuthController）落地后，可改为先 HTTP 登录再取 {@code data.token}—— 签名密钥同源，两种拿法对安全链的覆盖等价。
 */
final class TestAuthSupport {

  private TestAuthSupport() {}

  /** JSON Content-Type + {@code Authorization: Bearer <admin JWT>}。 */
  static HttpHeaders jsonHeaders(JwtTokenService tokens) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.setBearerAuth(tokens.issue("admin"));
    return headers;
  }
}
