package io.oryxos.web.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.oryxos.web.error.InvalidTokenException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** JWT 签发/解析：往返一致、过期拒绝、篡改拒绝。密钥用足 32 字节的测试值。 */
class JwtTokenServiceTest {

  private static final String SECRET = "test-secret-key-0123456789abcdef0123456789";

  private static JwtTokenService service(long ttlSeconds) {
    return new JwtTokenService(new AuthProperties(SECRET, ttlSeconds));
  }

  @Test
  @DisplayName("签发-解析往返：subject 是用户名")
  void issueThenParseRoundTrip() {
    JwtTokenService s = service(3600);
    String token = s.issue("admin");
    assertNotNull(token);
    assertEquals("admin", s.parse(token));
  }

  @Test
  @DisplayName("过期 token 拒绝")
  void expiredTokenRejected() throws InterruptedException {
    JwtTokenService s = service(1);
    String token = s.issue("admin");
    // AuthProperties 将 ≤0 的 TTL 兜底为 86400，无法"签发即过期"；签发 1s TTL 后等足 1.1s 使其过期
    Thread.sleep(1100);
    assertThrows(InvalidTokenException.class, () -> s.parse(token));
  }

  @DisplayName("异密钥/篡改签名拒绝")
  @Test
  void tamperedTokenRejected() {
    String token = service(3600).issue("admin");
    JwtTokenService otherKey =
        new JwtTokenService(new AuthProperties("other-secret-key-9876543210fedcba98765432", 3600));
    assertThrows(InvalidTokenException.class, () -> otherKey.parse(token));
  }
}
