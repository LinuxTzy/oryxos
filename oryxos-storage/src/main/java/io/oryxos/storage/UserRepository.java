package io.oryxos.storage;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** users 表的 Spring Data 仓库。 */
public interface UserRepository extends JpaRepository<UserRow, Long> {

  Optional<UserRow> findByUsername(String username);

  boolean existsByUsername(String username);
}
