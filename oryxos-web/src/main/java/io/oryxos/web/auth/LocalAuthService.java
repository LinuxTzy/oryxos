package io.oryxos.web.auth;

import io.oryxos.core.auth.UserAccount;
import io.oryxos.core.auth.UserStore;
import io.oryxos.web.error.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** 本地账密认证：查 users 表 + BCrypt 比对。依赖 core 的 {@link UserStore} 契约（不认 storage 实现）。 */
@Component
public class LocalAuthService implements AuthService {

  private final UserStore userStore;
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

  public LocalAuthService(UserStore userStore) {
    this.userStore = userStore;
  }

  @Override
  public String authenticate(String username, String password) {
    UserAccount account =
        userStore.findByUsername(username).orElseThrow(BadCredentialsException::new);
    if (!encoder.matches(password, account.passwordHash())) {
      throw new BadCredentialsException();
    }
    return account.username();
  }
}
