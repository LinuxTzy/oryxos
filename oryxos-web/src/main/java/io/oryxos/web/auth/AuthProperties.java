package io.oryxos.web.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 认证配置（32 节登录功能）。jwtSecret 缺省为开发默认值（≥32 字节，HS256 下限）——生产必须经 ORYXOS_JWT_SECRET 覆盖；tokenTtlSeconds 缺省
 * 86400（24h）。
 */
@ConfigurationProperties("oryxos.auth")
public record AuthProperties(String jwtSecret, long tokenTtlSeconds) {

  private static final String DEV_SECRET = "oryxos-dev-only-secret-change-me-in-production";
  private static final long DEFAULT_TTL = 86400L;

  public AuthProperties {
    if (jwtSecret == null || jwtSecret.length() < 32) {
      jwtSecret = DEV_SECRET;
    }
    if (tokenTtlSeconds <= 0) {
      tokenTtlSeconds = DEFAULT_TTL;
    }
  }
}
