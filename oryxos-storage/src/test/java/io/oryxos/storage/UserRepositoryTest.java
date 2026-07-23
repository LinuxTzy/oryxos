package io.oryxos.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** users 手工建表 + 按用户名查询（登录功能本地账户表，32 节）。 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

  @TempDir static Path dbDir;

  @DynamicPropertySource
  static void sqliteFile(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + dbDir.resolve("user-test.db"));
    registry.add("spring.datasource.driver-class-name", () -> "org.sqlite.JDBC");
    registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
    registry.add(
        "spring.jpa.database-platform", () -> "org.hibernate.community.dialect.SQLiteDialect");
    registry.add("spring.sql.init.mode", () -> "always");
  }

  @Autowired private UserRepository repository;

  @Test
  @DisplayName("手工建表脚本建出的 users 能存能按用户名读")
  void manualSchemaTableSupportsSaveAndRead() {
    UserRow row = new UserRow();
    row.setUsername("admin");
    row.setPasswordHash("$2a$10$fakehashfortest");
    repository.save(row);

    Optional<UserRow> found = repository.findByUsername("admin");
    assertTrue(found.isPresent());
    assertEquals("$2a$10$fakehashfortest", found.get().getPasswordHash());
    assertTrue(found.get().getCreatedAt() != null, "@PrePersist 生效——表由手工脚本建出");
    assertTrue(repository.existsByUsername("admin"));
    assertFalse(repository.existsByUsername("ghost"));
  }
}
