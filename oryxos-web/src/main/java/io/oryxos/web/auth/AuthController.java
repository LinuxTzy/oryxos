package io.oryxos.web.auth;

import io.oryxos.web.common.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证端点（32 节登录功能）：login 放行进 SecurityConfig 白名单；me 需有效 JWT（安全链拦截 + 过滤器注入 Authentication）。后期 SSO 在本类追加
 * /sso/authorize（重定向 IdP）与 /sso/callback（换发本系统 JWT）。
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  private final AuthService authService;
  private final JwtTokenService tokenService;

  public AuthController(AuthService authService, JwtTokenService tokenService) {
    this.authService = authService;
    this.tokenService = tokenService;
  }

  /** 登录：校验账密，签发 JWT。账密错误由 GlobalExceptionHandler 翻译为 401 + code=40101。 */
  @PostMapping("/login")
  public ApiResponse<LoginResponse> login(@RequestBody(required = false) LoginRequest body) {
    if (body == null
        || body.username() == null
        || body.username().isBlank()
        || body.password() == null) {
      throw new IllegalArgumentException("请求体缺少 username / password");
    }
    String username = authService.authenticate(body.username(), body.password());
    return ApiResponse.ok(new LoginResponse(tokenService.issue(username), username));
  }

  /**
   * 当前登录用户：前端启动时用它验证本地 token 是否仍有效。直接读 SecurityContext（过滤器已注入）， 不走方法参数注入——standalone MockMvc 测试没有
   * SecurityContextHolderAwareRequestFilter 包装 request。
   */
  @GetMapping("/me")
  public ApiResponse<AuthUserView> me() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return ApiResponse.ok(new AuthUserView(authentication.getName()));
  }

  /** 登录请求体：{@code {"username":"admin","password":"1"}}。 */
  public record LoginRequest(String username, String password) {}

  /** 登录结果：签发的 JWT + 登录名。 */
  public record LoginResponse(String token, String username) {}

  /** 当前用户视图。 */
  public record AuthUserView(String username) {}
}
