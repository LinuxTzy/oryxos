package io.oryxos.core.auth;

import java.util.Optional;

/**
 * 本地账户存取契约（依赖倒置）：web 模块的认证服务只认本接口，不认 storage 的 JPA 实现—— 与 {@code
 * io.oryxos.core.sandbox.SandboxWhitelistStore} 同模式。
 */
public interface UserStore {

  /** 按登录名查账户；不存在返回空。 */
  Optional<UserAccount> findByUsername(String username);

  /** 登录名是否已存在（播种幂等判断用）。 */
  boolean exists(String username);

  /** 新增一个账户。调用方负责幂等（先 exists 判断），username 唯一约束兜底。 */
  void save(UserAccount account);
}
