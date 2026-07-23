package io.oryxos.core.auth;

/**
 * 管理台本地账户（登录功能，32 节）。密码只持 BCrypt 哈希，绝不明文流转；后期 SSO 上线后本地账户仅作兜底。
 *
 * @param username 登录名（全库唯一）
 * @param passwordHash BCrypt 哈希
 */
public record UserAccount(String username, String passwordHash) {}
