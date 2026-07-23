package io.oryxos.web.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.oryxos.core.auth.UserAccount;
import io.oryxos.core.auth.UserStore;
import io.oryxos.web.error.BadCredentialsException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** 本地账密校验：正确通过、错误密码拒绝、不存在用户拒绝（不区分话术，防用户名枚举）。 */
class LocalAuthServiceTest {

  /** 内存 fake：契约是 core 的 UserStore，测试不碰 JPA。 */
  private static final class InMemoryUserStore implements UserStore {
    private final Map<String, UserAccount> accounts = new HashMap<>();

    void add(UserAccount account) {
      accounts.put(account.username(), account);
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
      return Optional.ofNullable(accounts.get(username));
    }

    @Override
    public boolean exists(String username) {
      return accounts.containsKey(username);
    }

    @Override
    public void save(UserAccount account) {
      add(account);
    }
  }

  private static LocalAuthService serviceWithAdmin(String rawPassword) {
    InMemoryUserStore store = new InMemoryUserStore();
    store.add(new UserAccount("admin", new BCryptPasswordEncoder().encode(rawPassword)));
    return new LocalAuthService(store);
  }

  @Test
  @DisplayName("正确账密返回用户名")
  void validCredentialsPass() {
    assertEquals("admin", serviceWithAdmin("1").authenticate("admin", "1"));
  }

  @Test
  @DisplayName("错误密码抛 BadCredentialsException")
  void wrongPasswordRejected() {
    assertThrows(
        BadCredentialsException.class, () -> serviceWithAdmin("1").authenticate("admin", "wrong"));
  }

  @Test
  @DisplayName("不存在用户抛 BadCredentialsException（与错误密码同话术）")
  void unknownUserRejected() {
    assertThrows(
        BadCredentialsException.class, () -> serviceWithAdmin("1").authenticate("ghost", "1"));
  }
}
