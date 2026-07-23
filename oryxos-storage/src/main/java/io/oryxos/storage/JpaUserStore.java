package io.oryxos.storage;

import io.oryxos.core.auth.UserAccount;
import io.oryxos.core.auth.UserStore;
import java.util.Optional;

/** {@link UserStore} 的 SQLite/JPA 实现：users 表 ↔ {@link UserAccount} 互转。 */
public class JpaUserStore implements UserStore {

  private final UserRepository repository;

  public JpaUserStore(UserRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<UserAccount> findByUsername(String username) {
    return repository
        .findByUsername(username)
        .map(r -> new UserAccount(r.getUsername(), r.getPasswordHash()));
  }

  @Override
  public boolean exists(String username) {
    return repository.existsByUsername(username);
  }

  @Override
  public void save(UserAccount account) {
    UserRow row = new UserRow();
    row.setUsername(account.username());
    row.setPasswordHash(account.passwordHash());
    repository.save(row);
  }
}
