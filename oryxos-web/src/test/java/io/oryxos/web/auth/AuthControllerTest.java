package io.oryxos.web.auth;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.oryxos.web.GlobalExceptionHandler;
import io.oryxos.web.error.BadCredentialsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * 登录端点 standalone MockMvc（与 WebSmokeIT 同模式）：登录成功发 token、账密错 40101、 /me 带有效 Bearer 返回当前用户。完整安全链（无
 * token 拒 401）由 JwtAuthFilterTest + JsonAuthenticationEntryPointTest 覆盖，不在 standalone 重复。
 */
class AuthControllerTest {

  private static final String SECRET = "test-secret-key-0123456789abcdef0123456789";

  private MockMvc mvc;
  private AuthService authService;
  private JwtTokenService tokenService;

  @BeforeEach
  void setUp() {
    authService = mock(AuthService.class);
    tokenService = new JwtTokenService(new AuthProperties(SECRET, 3600));
    mvc =
        MockMvcBuilders.standaloneSetup(new AuthController(authService, tokenService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .addFilters(new JwtAuthFilter(tokenService))
            .build();
  }

  @Test
  @DisplayName("登录成功返回 token 与用户名")
  void loginSuccess() throws Exception {
    when(authService.authenticate("admin", "1")).thenReturn("admin");

    mvc.perform(
            MockMvcRequestBuilders.post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"1\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(0))
        .andExpect(jsonPath("$.data.username").value("admin"))
        .andExpect(jsonPath("$.data.token").isString());
  }

  @Test
  @DisplayName("账密错误返回 401 + code=40101")
  void loginBadCredentials() throws Exception {
    when(authService.authenticate(anyString(), anyString()))
        .thenThrow(new BadCredentialsException());

    mvc.perform(
            MockMvcRequestBuilders.post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value(40101))
        .andExpect(jsonPath("$.message").value("用户名或密码错误"));
  }

  @Test
  @DisplayName("缺少 username/password 返回 400")
  void loginMissingFields() throws Exception {
    mvc.perform(
            MockMvcRequestBuilders.post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value(400));
  }

  @Test
  @DisplayName("/me 带有效 Bearer 返回当前用户名")
  void meWithToken() throws Exception {
    mvc.perform(
            MockMvcRequestBuilders.get("/api/v1/auth/me")
                .header("Authorization", "Bearer " + tokenService.issue("admin")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(0))
        .andExpect(jsonPath("$.data.username").value("admin"));
  }
}
