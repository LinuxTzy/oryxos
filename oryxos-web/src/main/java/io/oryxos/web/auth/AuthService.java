package io.oryxos.web.auth;

import io.oryxos.web.error.BadCredentialsException;

/**
 * 认证服务——SSO 预留扩展点。当前唯一实现是 {@link LocalAuthService}（本地账密）；后期 SSO 新增 SsoAuthService（回调拿 IdP 身份换本地会话）+
 * /auth/sso/authorize、/auth/sso/callback 端点， JWT 与过滤器不动。
 */
public interface AuthService {

  /**
   * 校验凭证，成功返回登录名。
   *
   * @throws BadCredentialsException 凭证无效（用户不存在或密码错误，话术不区分）
   */
  String authenticate(String username, String password);
}
