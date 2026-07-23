package io.oryxos.web.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** 未认证入口点：HTTP 401 + 统一信封（业务码 40100），不走默认 HTML 错误页。 */
class JsonAuthenticationEntryPointTest {

  @Test
  @DisplayName("401 + code=40100 JSON")
  void writes401Json() throws Exception {
    MockHttpServletResponse res = new MockHttpServletResponse();

    new JsonAuthenticationEntryPoint().commence(new MockHttpServletRequest(), res, null);

    assertEquals(401, res.getStatus());
    assertTrue(res.getContentType().startsWith("application/json"));
    assertTrue(res.getContentAsString().contains("\"code\":40100"));
    assertTrue(res.getContentAsString().contains("未认证或登录已过期"));
  }
}
