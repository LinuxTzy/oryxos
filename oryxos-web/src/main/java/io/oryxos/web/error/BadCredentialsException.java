package io.oryxos.web.error;

/** 登录账密校验失败。消息固定「用户名或密码错误」——不区分用户不存在/密码错，防用户名枚举； 由 GlobalExceptionHandler 映射 401 + 业务码 40101。 */
public class BadCredentialsException extends RuntimeException {

  public BadCredentialsException() {
    super("用户名或密码错误");
  }
}
