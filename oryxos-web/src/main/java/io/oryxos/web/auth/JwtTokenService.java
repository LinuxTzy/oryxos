package io.oryxos.web.auth;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.oryxos.web.error.InvalidTokenException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

/**
 * JWT 签发/校验（HS256）。claims 只放 {@code sub=username}；后期 SSO 换签发方时本类保持不变—— SSO 回调换发的也是这里的
 * token，过滤器与前端无感知。
 */
@Component
public class JwtTokenService {

  private final SecretKey key;
  private final long ttlSeconds;

  public JwtTokenService(AuthProperties props) {
    this.key = Keys.hmacShaKeyFor(props.jwtSecret().getBytes(StandardCharsets.UTF_8));
    this.ttlSeconds = props.tokenTtlSeconds();
  }

  /** 为指定用户名签发 token，有效期取自配置。 */
  public String issue(String username) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(username)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(ttlSeconds)))
        .signWith(key)
        .compact();
  }

  /** 解析 token 取用户名；过期/篡改/结构非法一律抛 {@link InvalidTokenException}。 */
  public String parse(String token) {
    try {
      return Jwts.parser()
          .verifyWith(key)
          .build()
          .parseSignedClaims(token)
          .getPayload()
          .getSubject();
    } catch (JwtException | IllegalArgumentException e) {
      throw new InvalidTokenException("token 无效或已过期", e);
    }
  }
}
