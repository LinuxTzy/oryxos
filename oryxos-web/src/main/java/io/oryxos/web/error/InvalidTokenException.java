package io.oryxos.web.error;

/** JWT 解析失败（过期 / 签名不符 / 结构非法）。过滤器捕获后按匿名处理，由入口点统一 401。 */
public class InvalidTokenException extends RuntimeException {

  public InvalidTokenException(String message, Throwable cause) {
    super(message, cause);
  }
}
